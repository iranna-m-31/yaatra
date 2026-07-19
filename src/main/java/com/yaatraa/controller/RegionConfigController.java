package com.yaatraa.controller;

import com.yaatraa.model.Region;
import com.yaatraa.repo.RegionRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.model.ServiceProvider;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
public class RegionConfigController {

  private final RegionRepository regionRepository;

  public RegionConfigController(RegionRepository regionRepository) {
    this.regionRepository = regionRepository;
  }

  @GetMapping("/regions")
  public ResponseEntity<Map<String, Object>> regions(
      @RequestParam(required = false) String state,
      @RequestParam(required = false) String status) {
    List<Region> regions =
        state != null && !state.isBlank()
            ? regionRepository.findByState(state, status)
            : regionRepository.findAll(status);
    List<String> states = regionRepository.findDistinctStates();
    List<Map<String, Object>> regionDtos =
        regions.stream().map(this::toDto).collect(Collectors.toList());
    return ResponseEntity.ok(Map.of("states", states, "regions", regionDtos));
  }

  private Map<String, Object> toDto(Region r) {
    return Map.of(
        "id", r.getId(),
        "name", r.getName(),
        "state", r.getState(),
        "centroidLat", r.getCentroidLat(),
        "centroidLng", r.getCentroidLng(),
        "defaultRadiusKm", r.getDefaultRadiusKm(),
        "status", r.getStatus() != null ? r.getStatus() : "LIVE");
  }
}

@RestController
@RequestMapping("/api/providers")
class ProviderBrowseController {

  private final ServiceProviderRepository serviceProviderRepository;

  ProviderBrowseController(ServiceProviderRepository serviceProviderRepository) {
    this.serviceProviderRepository = serviceProviderRepository;
  }

  @GetMapping("/nearby")
  public ResponseEntity<Map<String, Object>> nearby(@RequestParam String region) {
    List<ServiceProvider> providers =
        serviceProviderRepository.findActiveByRegion(region, null);
    List<Map<String, Object>> items =
        providers.stream()
            .map(
                p -> {
                  Map<String, Object> m = new LinkedHashMap<>();
                  m.put("id", p.getId());
                  m.put("businessName", p.getBusinessName());
                  m.put("categories", p.getCategories());
                  m.put("region", p.getRegion());
                  return m;
                })
            .collect(Collectors.toList());
    return ResponseEntity.ok(Map.of("region", region, "providers", items));
  }
}
