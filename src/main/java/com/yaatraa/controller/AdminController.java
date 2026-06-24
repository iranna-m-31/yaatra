package com.yaatraa.controller;

import com.yaatraa.repo.PlatformConfigRepository;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

  private final PlatformConfigRepository platformConfigRepository;

  public AdminController(PlatformConfigRepository platformConfigRepository) {
    this.platformConfigRepository = platformConfigRepository;
  }

  @GetMapping("/providers")
  public ResponseEntity<Map<String, Object>> listProviders(
      @org.springframework.web.bind.annotation.RequestParam(defaultValue = "PENDING") String kycStatus) {
    return ResponseEntity.ok(
        Map.of("providers", platformConfigRepository.findProvidersByKycStatus(kycStatus)));
  }

  @PatchMapping("/providers/{id}/kyc")
  public ResponseEntity<Map<String, String>> approveKyc(
      @PathVariable String id, @RequestBody Map<String, String> body) {
    String status = body.getOrDefault("kycStatus", "APPROVED");
    platformConfigRepository.updateProviderKycStatus(id, status);
    return ResponseEntity.ok(Map.of("id", id, "kycStatus", status));
  }

  @PatchMapping("/providers/{id}")
  public ResponseEntity<Map<String, Object>> updateProvider(
      @PathVariable String id, @RequestBody Map<String, Object> body) {
    if (body.containsKey("active")) {
      platformConfigRepository.updateProviderActive(id, Boolean.TRUE.equals(body.get("active")));
    }
    if (body.containsKey("kycStatus") && body.get("kycStatus") instanceof String kycStatus) {
      platformConfigRepository.updateProviderKycStatus(id, kycStatus);
    }
    return ResponseEntity.ok(Map.of("id", id, "updated", true));
  }
}
