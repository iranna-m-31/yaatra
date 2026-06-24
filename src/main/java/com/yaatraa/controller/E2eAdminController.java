package com.yaatraa.controller;

import com.yaatraa.repo.PlatformConfigRepository;
import com.yaatraa.service.E2eCatalogSeeder;
import com.yaatraa.service.E2eProviderSync;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** E2E-only admin endpoints — disabled in production via yaatraa.e2e.enabled=false. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@ConditionalOnProperty(name = "yaatraa.e2e.enabled", havingValue = "true")
public class E2eAdminController {

  private final PlatformConfigRepository platformConfigRepository;
  private final E2eCatalogSeeder e2eCatalogSeeder;
  private final E2eProviderSync e2eProviderSync;

  public E2eAdminController(
      PlatformConfigRepository platformConfigRepository,
      E2eCatalogSeeder e2eCatalogSeeder,
      E2eProviderSync e2eProviderSync) {
    this.platformConfigRepository = platformConfigRepository;
    this.e2eCatalogSeeder = e2eCatalogSeeder;
    this.e2eProviderSync = e2eProviderSync;
  }

  @PostMapping("/e2e/reset")
  public ResponseEntity<Map<String, String>> resetE2eData() {
    platformConfigRepository.resetE2eData();
    e2eCatalogSeeder.reseedCatalogIfEmpty();
    e2eProviderSync.ensurePilotSeedProviders();
    e2eProviderSync.syncCoorgProviders();
    return ResponseEntity.ok(Map.of("status", "reset"));
  }
}
