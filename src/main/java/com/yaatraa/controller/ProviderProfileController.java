package com.yaatraa.controller;

import com.yaatraa.model.ServiceProvider;
import com.yaatraa.repo.ProviderMediaRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/providers")
public class ProviderProfileController {

  private final ServiceProviderRepository serviceProviderRepository;
  private final ProviderMediaRepository providerMediaRepository;
  private final Path uploadDir;

  public ProviderProfileController(
      ServiceProviderRepository serviceProviderRepository,
      ProviderMediaRepository providerMediaRepository,
      @Value("${yaatraa.upload.dir:./uploads}") String uploadDir) {
    this.serviceProviderRepository = serviceProviderRepository;
    this.providerMediaRepository = providerMediaRepository;
    this.uploadDir = Paths.get(uploadDir);
  }

  @GetMapping("/me")
  public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal UserPrincipal principal) {
    requireProvider(principal);
    ServiceProvider provider =
        serviceProviderRepository
            .findByUserId(principal.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider profile not found"));
    List<Map<String, Object>> media = providerMediaRepository.findByProviderId(provider.getId());
    int onboardingStep = serviceProviderRepository.findOnboardingStep(provider.getId());
    return ResponseEntity.ok(
        Map.of(
            "id", provider.getId(),
            "businessName", provider.getBusinessName(),
            "categories", provider.getCategories(),
            "region", provider.getRegion(),
            "kycStatus", provider.getKycStatus(),
            "active", provider.isActive(),
            "onboardingStep", onboardingStep,
            "media", media));
  }

  @PatchMapping("/me/onboarding")
  public ResponseEntity<Map<String, Object>> updateOnboarding(
      @AuthenticationPrincipal UserPrincipal principal, @RequestBody Map<String, Object> body) {
    requireProvider(principal);
    ServiceProvider provider =
        serviceProviderRepository
            .findByUserId(principal.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider profile not found"));
    Object stepObj = body.get("step");
    if (!(stepObj instanceof Number stepNum)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "step required");
    }
    int step = stepNum.intValue();
    serviceProviderRepository.updateOnboardingStep(provider.getId(), step);
    return ResponseEntity.ok(Map.of("id", provider.getId(), "onboardingStep", step));
  }

  @PostMapping("/me/media")
  public ResponseEntity<Map<String, Object>> uploadMedia(
      @AuthenticationPrincipal UserPrincipal principal,
      @RequestParam("file") MultipartFile file,
      @RequestParam(defaultValue = "STAY_ROOM") String mediaType)
      throws IOException {
    requireProvider(principal);
    ServiceProvider provider =
        serviceProviderRepository
            .findByUserId(principal.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider profile not found"));
    if (file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File required");
    }
    Files.createDirectories(uploadDir);
    String ext = file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")
        ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'))
        : ".jpg";
    String filename = provider.getId() + "-" + UUID.randomUUID() + ext;
    Path target = uploadDir.resolve(filename);
    Files.write(target, file.getBytes());
    String url = "/uploads/" + filename;
    String id = UUID.randomUUID().toString();
    providerMediaRepository.save(id, provider.getId(), mediaType, url, Instant.now());
    return ResponseEntity.ok(Map.of("id", id, "url", url, "mediaType", mediaType));
  }

  private void requireProvider(UserPrincipal principal) {
    if (principal == null || principal.getRole() != Role.PROVIDER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Provider access required");
    }
  }
}
