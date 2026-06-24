package com.yaatraa.controller;

import com.yaatraa.repo.RegionRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfigController {

  private final RegionRepository regionRepository;

  public ConfigController(RegionRepository regionRepository) {
    this.regionRepository = regionRepository;
  }

  @GetMapping("/configs")
  public ResponseEntity<Map<String, Object>> configs(
      @AuthenticationPrincipal UserPrincipal principal) {
    String role = principal != null ? principal.getRole().name() : Role.TRAVELLER.name();
    List<String> liveRegions = regionRepository.findLiveRegionNames();
    return ResponseEntity.ok(
        Map.of(
            "role", role,
            "pilotRegions", liveRegions,
            "features",
                Map.of(
                    "itineraryAi", true,
                    "partialBooking", true,
                    "payAtProperty", true)));
  }
}
