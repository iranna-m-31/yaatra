package com.yaatraa.config;

import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Fails fast when production is started with default or missing secrets. */
@Component
@Profile("prod")
public class ProductionSecretsValidator implements ApplicationRunner {

  private static final Logger LOGGER = LoggerFactory.getLogger(ProductionSecretsValidator.class);

  private static final Set<String> WEAK_JWT_SECRETS =
      Set.of(
          "yaatraa-dev-secret-change-in-production-min-32-chars",
          "yaatraa-docker-secret-key-minimum-32-characters");

  @Value("${yaatraa.jwt.secret:}")
  private String jwtSecret;

  @Value("${yaatraa.admin.password:}")
  private String adminPassword;

  @Override
  public void run(ApplicationArguments args) {
    if (jwtSecret == null || jwtSecret.length() < 32 || WEAK_JWT_SECRETS.contains(jwtSecret)) {
      throw new IllegalStateException(
          "Production requires a strong JWT_SECRET (min 32 chars, not a default value). "
              + "Generate one with: openssl rand -base64 32");
    }
    if (adminPassword == null || adminPassword.isBlank()) {
      throw new IllegalStateException(
          "Production requires YAATRAA_ADMIN_PASSWORD to bootstrap the admin account.");
    }
    LOGGER.info("Production secrets validated");
  }
}
