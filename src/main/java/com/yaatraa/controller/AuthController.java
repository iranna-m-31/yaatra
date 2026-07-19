package com.yaatraa.controller;

import com.yaatraa.config.JwtService;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.User;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.repo.UserRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import com.yaatraa.util.RegionCentroidService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UserRepository userRepository;
  private final ServiceProviderRepository serviceProviderRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final RegionCentroidService regionCentroidService;

  public AuthController(
      UserRepository userRepository,
      ServiceProviderRepository serviceProviderRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      RegionCentroidService regionCentroidService) {
    this.userRepository = userRepository;
    this.serviceProviderRepository = serviceProviderRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.regionCentroidService = regionCentroidService;
  }

  @PostMapping("/register")
  public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
    if (request.email() == null || request.password() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password required");
    }
    String email = request.email().trim().toLowerCase();
    Role role = request.role() != null ? request.role() : Role.TRAVELLER;
    if (role == Role.ADMIN) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(Map.of("message", "Admin accounts cannot be registered"));
    }

    userRepository
        .findByEmail(email)
        .ifPresent(
            u -> {
              throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
            });

    if (role == Role.PROVIDER) {
      if (request.businessName() == null || request.businessName().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Business name required for providers");
      }
      if (request.region() == null || request.region().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Region required for providers");
      }
    }

    User user =
        User.builder()
            .id(UUID.randomUUID().toString())
            .email(email)
            .passwordHash(passwordEncoder.encode(request.password()))
            .role(role.name())
            .displayName(
                request.displayName() != null && !request.displayName().isBlank()
                    ? request.displayName()
                    : email.split("@")[0])
            .emailVerified(false)
            .createdAt(Instant.now())
            .build();
    userRepository.save(user);

    if (role == Role.PROVIDER) {
      Set<String> categories =
          request.categories() != null && !request.categories().isEmpty()
              ? request.categories().stream().map(String::trim).map(String::toUpperCase).collect(java.util.stream.Collectors.toSet())
              : java.util.Set.of("STAY");
      // For claimable seed provider, just use first category
      String primaryCategory = categories.iterator().next();
      var claimable =
          serviceProviderRepository.findClaimableSeedProvider(request.region(), primaryCategory);
      if (claimable.isPresent()) {
        ServiceProvider provider = claimable.get();
        provider.setUserId(user.getId());
        provider.setCategories(categories);
        if (request.businessName() != null && !request.businessName().isBlank()) {
          provider.setBusinessName(request.businessName().trim());
        }
        serviceProviderRepository.save(provider);
      } else {
        double[] centroid = regionCentroidService.forRegion(request.region());
        ServiceProvider provider =
            ServiceProvider.builder()
                .id(UUID.randomUUID().toString())
                .userId(user.getId())
                .businessName(request.businessName().trim())
                .categories(categories)
                .region(request.region())
                .latitude(centroid[0])
                .longitude(centroid[1])
                .serviceRadiusKm(20.0)
                .kycStatus("PENDING")
                .basePrice(BigDecimal.ZERO)
                .capacity(10)
                .active(false)
                .onboardingStep(0)
                .build();
        serviceProviderRepository.save(provider);
      }
    } else if (request.providerId() != null && !request.providerId().isBlank()) {
      serviceProviderRepository
          .findById(request.providerId())
          .ifPresentOrElse(
              provider -> {
                provider.setUserId(user.getId());
                serviceProviderRepository.save(provider);
              },
              () -> {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unknown provider id: " + request.providerId());
              });
    }

    return ResponseEntity.status(HttpStatus.CREATED).body(authResponse(user));
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
    User user =
        userRepository
            .findByEmail(request.email().trim().toLowerCase())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
    return ResponseEntity.ok(authResponse(user));
  }

  @PostMapping("/link-provider")
  public ResponseEntity<Map<String, Object>> linkProvider(
      @RequestBody LinkProviderRequest request,
      @org.springframework.security.core.annotation.AuthenticationPrincipal
          com.yaatraa.security.UserPrincipal principal) {
    if (principal == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
    }
    if (principal.getRole() != Role.PROVIDER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Provider role required");
    }
    if (request.providerId() == null || request.providerId().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "providerId required");
    }
    serviceProviderRepository
        .findById(request.providerId())
        .ifPresentOrElse(
            provider -> {
              provider.setUserId(principal.getId());
              serviceProviderRepository.save(provider);
            },
            () -> {
              throw new ResponseStatusException(
                  HttpStatus.BAD_REQUEST, "Unknown provider id: " + request.providerId());
            });
    User user =
        userRepository
            .findById(principal.getId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    return ResponseEntity.ok(authResponse(user));
  }

  private Map<String, Object> authResponse(User user) {
    UserPrincipal principal =
        new UserPrincipal(
            user.getId(),
            user.getEmail(),
            user.getPasswordHash(),
            Role.fromString(user.getRole()),
            user.getDisplayName());
    return Map.of(
        "token", jwtService.generateToken(principal),
        "user",
            Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "displayName", user.getDisplayName()));
  }

  public record RegisterRequest(
      String email,
      String password,
      String displayName,
      Role role,
      String providerId,
      String businessName,
      String region,
      Set<String> categories) {}

  public record LoginRequest(String email, String password) {}

  public record LinkProviderRequest(String providerId) {}
}
