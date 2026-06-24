package com.yaatraa.config;

import com.yaatraa.model.User;
import com.yaatraa.repo.UserRepository;
import com.yaatraa.security.Role;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {

  private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final String adminEmail;
  private final String adminPassword;

  public AdminBootstrap(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      @Value("${yaatraa.admin.email:admin@yaatraa.local}") String adminEmail,
      @Value("${yaatraa.admin.password:}") String adminPassword) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.adminEmail = adminEmail.trim().toLowerCase();
    this.adminPassword = adminPassword;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (adminPassword == null || adminPassword.isBlank()) {
      LOGGER.warn("YAATRAA_ADMIN_PASSWORD not set — admin bootstrap skipped");
      return;
    }
    userRepository
        .findByEmail(adminEmail)
        .ifPresentOrElse(
            existing -> {
              if (!Role.ADMIN.name().equals(existing.getRole())) {
                existing.setRole(Role.ADMIN.name());
                userRepository.save(existing);
                LOGGER.info("Promoted existing user {} to ADMIN", adminEmail);
              }
            },
            () -> {
              User admin =
                  User.builder()
                      .id(UUID.randomUUID().toString())
                      .email(adminEmail)
                      .passwordHash(passwordEncoder.encode(adminPassword))
                      .role(Role.ADMIN.name())
                      .displayName("Yaatraa Admin")
                      .emailVerified(true)
                      .createdAt(Instant.now())
                      .build();
              userRepository.save(admin);
              LOGGER.info("Bootstrapped admin user {}", adminEmail);
            });
  }
}
