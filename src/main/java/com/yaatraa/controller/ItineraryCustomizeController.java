package com.yaatraa.controller;

import com.yaatraa.model.Itinerary;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.PlatformConfigRepository;
import com.yaatraa.service.ItineraryCustomizeService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/itineraries")
public class ItineraryCustomizeController {

  private final ItineraryCustomizeService customizeService;
  private final ItineraryRepository itineraryRepository;

  public ItineraryCustomizeController(
      ItineraryCustomizeService customizeService, ItineraryRepository itineraryRepository) {
    this.customizeService = customizeService;
    this.itineraryRepository = itineraryRepository;
  }

  @PatchMapping("/{id}/customize")
  public ResponseEntity<Map<String, Object>> customize(
      @PathVariable String id, @RequestBody Map<String, Object> body) {
    Itinerary updated = customizeService.customize(id, body);
    return ResponseEntity.ok(
        Map.of(
            "id", updated.getId(),
            "totalCostPerPerson", updated.getTotalCostPerPerson(),
            "dayScheduleJson", updated.getDayScheduleJson()));
  }

  @GetMapping("/{id}/detail")
  public ResponseEntity<Map<String, Object>> getDetail(@PathVariable String id) {
    Itinerary itinerary =
        itineraryRepository
            .findById(id)
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND, "Itinerary not found"));
    return ResponseEntity.ok(
        Map.of(
            "id", itinerary.getId(),
            "summary", itinerary.getSummary() != null ? itinerary.getSummary() : "",
            "dayScheduleJson", itinerary.getDayScheduleJson() != null ? itinerary.getDayScheduleJson() : "{}",
            "totalCostPerPerson", itinerary.getTotalCostPerPerson()));
  }
}
