package com.yaatraa.controller;

import com.yaatraa.model.Place;
import com.yaatraa.model.Region;
import com.yaatraa.repo.PlaceRepository;
import com.yaatraa.repo.RegionRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/catalog")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCatalogController {

  private final RegionRepository regionRepository;
  private final PlaceRepository placeRepository;

  public AdminCatalogController(RegionRepository regionRepository, PlaceRepository placeRepository) {
    this.regionRepository = regionRepository;
    this.placeRepository = placeRepository;
  }

  @GetMapping("/regions")
  public ResponseEntity<Map<String, Object>> listRegions() {
    return ResponseEntity.ok(Map.of("regions", regionRepository.findAll()));
  }

  @PostMapping("/regions")
  public ResponseEntity<Region> createRegion(@RequestBody Map<String, Object> body) {
    Region region = mapRegion(body, null);
    if (region.getId() == null || region.getId().isBlank()) {
      region =
          Region.builder()
              .id("region-" + region.getName().toLowerCase().replaceAll("\\s+", "-"))
              .name(region.getName())
              .state(region.getState())
              .centroidLat(region.getCentroidLat())
              .centroidLng(region.getCentroidLng())
              .defaultRadiusKm(region.getDefaultRadiusKm())
              .status(region.getStatus() != null ? region.getStatus() : "PREVIEW")
              .build();
    }
    return ResponseEntity.status(HttpStatus.CREATED).body(regionRepository.save(region));
  }

  @PatchMapping("/regions/{id}")
  public ResponseEntity<Region> updateRegion(
      @PathVariable String id, @RequestBody Map<String, Object> body) {
    Region existing =
        regionRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Region not found"));
    Region updated = mergeRegion(existing, body);
    return ResponseEntity.ok(regionRepository.save(updated));
  }

  @DeleteMapping("/regions/{id}")
  public ResponseEntity<Map<String, String>> deleteRegion(@PathVariable String id) {
    regionRepository.deleteById(id);
    return ResponseEntity.ok(Map.of("id", id, "deleted", "true"));
  }

  @GetMapping("/places")
  public ResponseEntity<Map<String, Object>> listPlaces() {
    return ResponseEntity.ok(Map.of("places", placeRepository.findAll(null)));
  }

  @PostMapping("/places")
  public ResponseEntity<Place> createPlace(@RequestBody Map<String, Object> body) {
    Place place = mapPlace(body, UUID.randomUUID().toString());
    return ResponseEntity.status(HttpStatus.CREATED).body(placeRepository.save(place));
  }

  @PatchMapping("/places/{id}")
  public ResponseEntity<Place> updatePlace(
      @PathVariable String id, @RequestBody Map<String, Object> body) {
    Place existing =
        placeRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found"));
    Place updated = mergePlace(existing, body);
    return ResponseEntity.ok(placeRepository.save(updated));
  }

  @DeleteMapping("/places/{id}")
  public ResponseEntity<Map<String, String>> deletePlace(@PathVariable String id) {
    placeRepository.deleteById(id);
    return ResponseEntity.ok(Map.of("id", id, "deleted", "true"));
  }

  @PostMapping("/places/import")
  public ResponseEntity<Map<String, Object>> importPlaces(@RequestBody Map<String, Object> body) {
    Object rowsObj = body.get("places");
    if (!(rowsObj instanceof List<?> rows)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected places array");
    }
    List<Place> imported = new ArrayList<>();
    for (Object row : rows) {
      if (row instanceof Map<?, ?> map) {
        @SuppressWarnings("unchecked")
        Place place = mapPlace((Map<String, Object>) map, UUID.randomUUID().toString());
        imported.add(placeRepository.save(place));
      }
    }
    return ResponseEntity.ok(
        Map.of("imported", imported.size(), "places", imported));
  }

  @PostMapping("/places/import-csv")
  public ResponseEntity<Map<String, Object>> importPlacesCsv(@RequestBody Map<String, String> body) {
    String csv = body.get("csv");
    if (csv == null || csv.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "csv field required");
    }
    String[] lines = csv.split("\\r?\\n");
    List<Place> imported = new ArrayList<>();
    for (int i = 0; i < lines.length; i++) {
      String line = lines[i].trim();
      if (line.isEmpty() || (i == 0 && line.toLowerCase().startsWith("name,"))) {
        continue;
      }
      String[] parts = line.split(",", -1);
      if (parts.length < 6) {
        continue;
      }
      Place place =
          Place.builder()
              .id(UUID.randomUUID().toString())
              .name(parts[0].trim())
              .category(parts[1].trim())
              .region(parts[2].trim())
              .latitude(Double.parseDouble(parts[3].trim()))
              .longitude(Double.parseDouble(parts[4].trim()))
              .entryFee(new BigDecimal(parts[5].trim()))
              .popularityScore(parts.length > 6 ? Integer.parseInt(parts[6].trim()) : 50)
              .description(parts.length > 7 ? parts[7].trim() : null)
              .ticketAvailability("NOT_APPLICABLE")
              .build();
      imported.add(placeRepository.save(place));
    }
    return ResponseEntity.ok(Map.of("imported", imported.size(), "places", imported));
  }

  private Region mapRegion(Map<String, Object> body, String defaultId) {
    return Region.builder()
        .id(stringVal(body, "id", defaultId))
        .name(requiredString(body, "name"))
        .state(requiredString(body, "state"))
        .centroidLat(doubleVal(body, "centroidLat"))
        .centroidLng(doubleVal(body, "centroidLng"))
        .defaultRadiusKm(doubleVal(body, "defaultRadiusKm", 25.0))
        .status(stringVal(body, "status", "PREVIEW"))
        .build();
  }

  private Region mergeRegion(Region existing, Map<String, Object> body) {
    return Region.builder()
        .id(existing.getId())
        .name(stringVal(body, "name", existing.getName()))
        .state(stringVal(body, "state", existing.getState()))
        .centroidLat(body.containsKey("centroidLat") ? doubleVal(body, "centroidLat") : existing.getCentroidLat())
        .centroidLng(body.containsKey("centroidLng") ? doubleVal(body, "centroidLng") : existing.getCentroidLng())
        .defaultRadiusKm(
            body.containsKey("defaultRadiusKm")
                ? doubleVal(body, "defaultRadiusKm")
                : existing.getDefaultRadiusKm())
        .status(stringVal(body, "status", existing.getStatus()))
        .build();
  }

  private Place mapPlace(Map<String, Object> body, String id) {
    return Place.builder()
        .id(stringVal(body, "id", id))
        .name(requiredString(body, "name"))
        .category(requiredString(body, "category"))
        .region(requiredString(body, "region"))
        .latitude(doubleVal(body, "latitude"))
        .longitude(doubleVal(body, "longitude"))
        .entryFee(
            body.containsKey("entryFee")
                ? new BigDecimal(String.valueOf(body.get("entryFee")))
                : BigDecimal.ZERO)
        .popularityScore(
            body.containsKey("popularityScore") ? intVal(body, "popularityScore") : 50)
        .description(stringVal(body, "description", null))
        .ticketRequired(body.containsKey("ticketRequired") ? boolVal(body, "ticketRequired") : null)
        .ticketAuthority(stringVal(body, "ticketAuthority", null))
        .ticketBookingUrl(stringVal(body, "ticketBookingUrl", null))
        .ticketAvailability(stringVal(body, "ticketAvailability", "NOT_APPLICABLE"))
        .build();
  }

  private Place mergePlace(Place existing, Map<String, Object> body) {
    Map<String, Object> merged = new LinkedHashMap<>();
    merged.put("id", existing.getId());
    merged.put("name", existing.getName());
    merged.put("category", existing.getCategory());
    merged.put("region", existing.getRegion());
    merged.put("latitude", existing.getLatitude());
    merged.put("longitude", existing.getLongitude());
    merged.put("entryFee", existing.getEntryFee());
    merged.put("popularityScore", existing.getPopularityScore());
    merged.put("description", existing.getDescription());
    merged.put("ticketRequired", existing.getTicketRequired());
    merged.put("ticketAuthority", existing.getTicketAuthority());
    merged.put("ticketBookingUrl", existing.getTicketBookingUrl());
    merged.put("ticketAvailability", existing.getTicketAvailability());
    merged.putAll(body);
    return mapPlace(merged, existing.getId());
  }

  private String requiredString(Map<String, Object> body, String key) {
    String value = stringVal(body, key, null);
    if (value == null || value.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, key + " required");
    }
    return value;
  }

  private String stringVal(Map<String, Object> body, String key, String defaultValue) {
    Object value = body.get(key);
    return value != null ? String.valueOf(value) : defaultValue;
  }

  private double doubleVal(Map<String, Object> body, String key) {
    return doubleVal(body, key, 0.0);
  }

  private double doubleVal(Map<String, Object> body, String key, double defaultValue) {
    Object value = body.get(key);
    if (value == null) {
      return defaultValue;
    }
    if (value instanceof Number number) {
      return number.doubleValue();
    }
    return Double.parseDouble(String.valueOf(value));
  }

  private int intVal(Map<String, Object> body, String key) {
    Object value = body.get(key);
    if (value instanceof Number number) {
      return number.intValue();
    }
    return Integer.parseInt(String.valueOf(value));
  }

  private boolean boolVal(Map<String, Object> body, String key) {
    Object value = body.get(key);
    if (value instanceof Boolean b) {
      return b;
    }
    return Boolean.parseBoolean(String.valueOf(value));
  }
}
