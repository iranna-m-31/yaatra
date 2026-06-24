package com.yaatraa.restate;

import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.model.Waypoint;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.repo.WaypointRepository;
import com.yaatraa.service.ItineraryRulesEngine;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.ObjectContext;
import dev.restate.sdk.SharedObjectContext;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.annotation.Shared;
import dev.restate.sdk.common.StateKey;
import dev.restate.sdk.springboot.RestateVirtualObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateVirtualObject
public class ItineraryGenerationJob {

  private static final Logger LOGGER = LoggerFactory.getLogger(ItineraryGenerationJob.class);
  private static final StateKey<String> STATUS = StateKey.of("status", String.class);
  private static final StateKey<Integer> VARIANT_COUNT = StateKey.of("variantCount", Integer.class);

  private final TripRepository tripRepository;
  private final WaypointRepository waypointRepository;
  private final ItineraryRepository itineraryRepository;
  private final ItineraryRulesEngine rulesEngine;
  private final Optional<com.yaatraa.service.ItineraryAiService> itineraryAiService;

  public ItineraryGenerationJob(
      TripRepository tripRepository,
      WaypointRepository waypointRepository,
      ItineraryRepository itineraryRepository,
      ItineraryRulesEngine rulesEngine,
      Optional<com.yaatraa.service.ItineraryAiService> itineraryAiService) {
    this.tripRepository = tripRepository;
    this.waypointRepository = waypointRepository;
    this.itineraryRepository = itineraryRepository;
    this.rulesEngine = rulesEngine;
    this.itineraryAiService = itineraryAiService;
  }

  @Handler
  public void generate(ObjectContext ctx, String tripId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          ctx.set(STATUS, "RUNNING");
          Trip trip =
              tripRepository
                  .findById(tripId)
                  .orElseThrow(() -> new IllegalStateException("Trip not found"));
          List<Waypoint> waypoints = waypointRepository.findByTripId(tripId);
          List<Itinerary> variants =
              rulesEngine.generateVariants(
                  trip, waypoints, trip.getGroupSize() != null ? trip.getGroupSize() : 1);
          itineraryAiService.ifPresent(ai -> ai.enrichVariants(trip, waypoints, variants));
          itineraryRepository.deleteByTripId(tripId);
          for (Itinerary variant : variants) {
            variant.setId(UUID.randomUUID().toString());
            itineraryRepository.save(variant);
          }
          trip.setStatus("PLANS_GENERATED");
          tripRepository.save(trip);
          ctx.set(VARIANT_COUNT, variants.size());
          ctx.set(STATUS, "COMPLETED");
          LOGGER.info("Generated {} itinerary variants for trip {}", variants.size(), tripId);
        });
  }

  @Shared
  public Map<String, Object> getStatus(SharedObjectContext ctx) {
    Map<String, Object> result = new HashMap<>();
    result.put("tripId", ctx.key());
    result.put("status", ctx.get(STATUS).orElse("PENDING"));
    result.put("variantCount", ctx.get(VARIANT_COUNT).orElse(0));
    return result;
  }
}
