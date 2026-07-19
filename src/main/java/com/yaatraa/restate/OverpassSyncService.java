package com.yaatraa.restate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.yaatraa.model.Place;
import com.yaatraa.repo.PlaceRepository;
import com.yaatraa.service.OverpassClient;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RestateService
public class OverpassSyncService {

  private static final Logger LOGGER = LoggerFactory.getLogger(OverpassSyncService.class);

  // Restate service key for the sync scheduler
  public static final String SERVICE_KEY = "overpass-sync";

  private final PlaceRepository placeRepository;
  private final OverpassClient overpassClient;
  private final ObjectMapper objectMapper;

  // In-memory state for tracking scheduled regions (Restate durable state would be used in production)
  private final Map<String, SyncState> syncStates = new ConcurrentHashMap<>();

  public OverpassSyncService(PlaceRepository placeRepository, OverpassClient overpassClient, ObjectMapper objectMapper) {
    this.placeRepository = placeRepository;
    this.overpassClient = overpassClient;
    this.objectMapper = objectMapper;
  }

  @Handler
  public void scheduleRegionSync(Context ctx, String regionName) {
    SyncState state = syncStates.computeIfAbsent(regionName, k -> new SyncState());
    state.scheduled = true;
    state.regionName = regionName;

    // Schedule recurring sync using Restate's durable sleep
    ctx.run("schedule-sync-" + regionName, () -> {
      while (state.scheduled) {
        try {
          syncRegion(regionName);
        } catch (Exception e) {
          LOGGER.error("Sync failed for region {}: {}", regionName, e.getMessage());
        }
        // Sleep for 24 hours (using Restate's durable sleep)
        ctx.sleep(Duration.ofHours(24));
      }
    });
  }

  @Handler
  public void cancelRegionSync(Context ctx, String regionName) {
    SyncState state = syncStates.get(regionName);
    if (state != null) {
      state.scheduled = false;
      LOGGER.info("Cancelled sync for region: {}", regionName);
    }
  }

  @Handler
  public SyncStatus getSyncStatus(Context ctx, String regionName) {
    SyncState state = syncStates.get(regionName);
    if (state == null) {
      return new SyncStatus(regionName, false, null, 0, 0, "NOT_SCHEDULED");
    }
    return new SyncStatus(
        regionName,
        state.scheduled,
        state.lastSyncTime,
        state.lastSyncedCount,
        state.lastDeprecatedCount,
        state.lastSyncTime != null ? "ACTIVE" : "PENDING"
    );
  }

  @Handler
  public SyncResult triggerManualSync(Context ctx, String regionName) {
    try {
      int synced = syncRegion(regionName);
      return new SyncResult(regionName, true, synced, 0, "Manual sync completed");
    } catch (Exception e) {
      LOGGER.error("Manual sync failed for region {}: {}", regionName, e.getMessage());
      return new SyncResult(regionName, false, 0, 0, "Error: " + e.getMessage());
    }
  }

  private int syncRegion(String regionName) {
    LOGGER.info("Starting Overpass sync for region: {}", regionName);

    // Get existing places for this region from DB
    List<Place> existingPlaces = placeRepository.findByRegion(regionName, null);
    Set<String> existingIds = new HashSet<>();
    Map<String, Place> existingById = new HashMap<>();
    for (Place p : existingPlaces) {
      existingIds.add(p.getId());
      existingById.put(p.getId(), p);
    }

    // Get region centroid for Overpass query
    Place centroid = placeRepository.findByRegion(regionName, null).stream()
        .findFirst()
        .orElse(null);

    if (centroid == null || centroid.getLatitude() == null || centroid.getLongitude() == null) {
      LOGGER.warn("No centroid found for region {}, skipping sync", regionName);
      return 0;
    }

    // Query Overpass for POIs in this region (50km radius)
    JsonNode overpassResult = overpassClient.queryPois(
        centroid.getLatitude(),
        centroid.getLongitude(),
        50000, // 50km radius
        null // all categories
    );

    if (overpassResult == null || !overpassResult.has("elements")) {
      LOGGER.warn("No Overpass result for region: {}", regionName);
      return 0;
    }

    int syncedCount = 0;
    int deprecatedCount = 0;
    Set<String> seenOverpassIds = new HashSet<>();

    // Process Overpass elements
    for (JsonNode element : overpassResult.get("elements")) {
      try {
        Place place = parseOverpassElement(element, regionName);
        if (place == null) continue;

        String overpassId = place.getId();
        seenOverpassIds.add(overpassId);

        Place existing = existingById.get(overpassId);
        if (existing != null) {
          // Update existing place
          existing.setLatitude(place.getLatitude());
          existing.setLongitude(place.getLongitude());
          existing.setCategory(place.getCategory());
          existing.setName(place.getName());
          existing.setEntryFee(place.getEntryFee());
          existing.setPopularityScore(place.getPopularityScore());
          existing.setDescription(place.getDescription());
          existing.setLastSyncedAt(OffsetDateTime.now());
          existing.setSyncStatus("ACTIVE");
          existing.setDeprecated(false);
          placeRepository.save(existing);
          syncedCount++;
        } else {
          // Insert new place
          place.setId(overpassId);
          place.setSource("OVERPASS");
          place.setLastSyncedAt(OffsetDateTime.now());
          place.setSyncStatus("ACTIVE");
          place.setDeprecated(false);
          placeRepository.save(place);
          syncedCount++;
        }
      } catch (Exception e) {
        LOGGER.warn("Failed to process Overpass element: {}", e.getMessage());
      }
    }

    // Mark places not seen in Overpass as deprecated
    for (Place existing : existingPlaces) {
      if (!seenOverpassIds.contains(existing.getId()) && !existing.getDeprecated()) {
        existing.setDeprecated(true);
        existing.setSyncStatus("DEPRECATED");
        existing.setLastSyncedAt(OffsetDateTime.now());
        placeRepository.save(existing);
        deprecatedCount++;
      }
    }

    // Update sync state
    SyncState state = syncStates.get(regionName);
    if (state != null) {
      state.lastSyncTime = OffsetDateTime.now();
      state.lastSyncedCount = syncedCount;
      state.lastDeprecatedCount = deprecatedCount;
    }

    LOGGER.info("Completed sync for region {}: {} synced, {} deprecated",
        regionName, syncedCount, deprecatedCount);
    return syncedCount;
  }

  private Place parseOverpassElement(JsonNode element, String regionName) {
    if (!element.has("lat") || !element.has("lon")) return null;
    if (!element.has("tags")) return null;

    JsonNode tags = element.get("tags");
    String name = tags.has("name") ? tags.get("name").asText() : null;
    if (name == null || name.isBlank()) return null;

    String category = determineCategory(tags);

    // Generate stable ID from Overpass element ID
    String overpassId = "osm-" + element.get("type").asText() + "-" + element.get("id").asText();

    return Place.builder()
        .id(overpassId)
        .name(name)
        .category(category)
        .region(regionName)
        .latitude(element.get("lat").asDouble())
        .longitude(element.get("lon").asDouble())
        .category(category)
        .popularityScore(calculatePopularity(tags))
        .entryFee(null)
        .description(buildDescription(tags))
        .source("OVERPASS")
        .syncStatus("ACTIVE")
        .deprecated(false)
        .build();
  }

  private String determineCategory(JsonNode tags) {
    if (tags.has("tourism")) {
      String tourism = tags.get("tourism").asText();
      if ("attraction".equals(tourism) || "viewpoint".equals(tourism)) return "viewpoint";
      if ("hotel".equals(tourism) || "guest_house".equals(tourism) || "hostel".equals(tourism)) return "stay";
      if ("museum".equals(tourism)) return "heritage";
      if ("artwork".equals(tourism)) return "heritage";
      return "attraction";
    }
    if (tags.has("historic")) return "heritage";
    if (tags.has("natural")) {
      String natural = tags.get("natural").asText();
      if ("waterfall".equals(natural)) return "waterfall";
      if ("peak".equals(natural)) return "viewpoint";
      if ("spring".equals(natural)) return "viewpoint";
      return "viewpoint";
    }
    if (tags.has("leisure")) {
      String leisure = tags.get("leisure").asText();
      if ("park".equals(leisure) || "garden".equals(leisure)) return "garden";
      if ("beach_resort".equals(leisure)) return "beach";
      return "attraction";
    }
    if (tags.has("amenity")) {
      String amenity = tags.get("amenity").asText();
      if ("restaurant".equals(amenity) || "cafe".equals(amenity)) return "food";
      if ("place_of_worship".equals(amenity)) return "temple";
      return "amenity";
    }
    return "attraction";
  }

  private int calculatePopularity(JsonNode tags) {
    int score = 50; // base
    if (tags.has("name")) score += 10;
    if (tags.has("wikipedia")) score += 20;
    if (tags.has("wikidata")) score += 15;
    if (tags.has("website")) score += 10;
    if (tags.has("opening_hours")) score += 5;
    return Math.min(score, 100);
  }

  private String buildDescription(JsonNode tags) {
    List<String> parts = new ArrayList<>();
    if (tags.has("description")) parts.add(tags.get("description").asText());
    if (tags.has("opening_hours")) parts.add("Hours: " + tags.get("opening_hours").asText());
    if (tags.has("phone")) parts.add("Phone: " + tags.get("phone").asText());
    if (tags.has("website")) parts.add("Web: " + tags.get("website").asText());
    return String.join(" | ", parts);
  }

  private static class SyncState {
    String regionName;
    boolean scheduled = false;
    OffsetDateTime lastSyncTime;
    int lastSyncedCount = 0;
    int lastDeprecatedCount = 0;
  }

  public record SyncStatus(
      String regionName,
      boolean scheduled,
      OffsetDateTime lastSyncTime,
      int lastSyncedCount,
      int lastDeprecatedCount,
      String status
  ) {}

  public record SyncResult(
      String regionName,
      boolean success,
      int syncedCount,
      int deprecatedCount,
      String message
  ) {}
}