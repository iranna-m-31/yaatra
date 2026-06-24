package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.TripService;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.model.TripWaypointInput;
import com.yaatraa.model.Waypoint;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.repo.WaypointRepository;
import com.yaatraa.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service("tripService")
public class TripServiceImpl implements TripService {

  private final TripRepository tripRepository;
  private final WaypointRepository waypointRepository;
  private final ItineraryRepository itineraryRepository;
  private final ItineraryRulesEngine rulesEngine;
  private final java.util.Optional<ItineraryAiService> itineraryAiService;

  public TripServiceImpl(
      TripRepository tripRepository,
      WaypointRepository waypointRepository,
      ItineraryRepository itineraryRepository,
      ItineraryRulesEngine rulesEngine,
      java.util.Optional<ItineraryAiService> itineraryAiService) {
    this.tripRepository = tripRepository;
    this.waypointRepository = waypointRepository;
    this.itineraryRepository = itineraryRepository;
    this.rulesEngine = rulesEngine;
    this.itineraryAiService = itineraryAiService;
  }

  @Override
  public JsonApiResponseEntity<Trip> findAll(JsonApiServiceContext context, Trip entity) {
    List<Trip> trips = tripRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount(tripRepository.count());
    return JsonApiResponseEntity.ofMany(trips, meta);
  }

  @Override
  public JsonApiResponseEntity<Trip> findById(JsonApiServiceContext context, Trip entity) {
    String id = context.getPathVariable("id");
    Trip trip =
        tripRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    return JsonApiResponseEntity.of(trip);
  }

  @Override
  public JsonApiResponseEntity<Trip> create(JsonApiServiceContext context, Trip entity) {
    UserPrincipal principal = currentUser();
    Trip trip =
        Trip.builder()
            .id(UUID.randomUUID().toString())
            .userId(principal != null ? principal.getId() : entity.getUserId())
            .title(entity.getTitle())
            .status(entity.getStatus() != null ? entity.getStatus() : "DRAFT")
            .startPoint(entity.getStartPoint())
            .destinationRegion(entity.getDestinationRegion())
            .days(entity.getDays())
            .budgetTier(entity.getBudgetTier())
            .travelStyle(entity.getTravelStyle())
            .groupSize(entity.getGroupSize() != null ? entity.getGroupSize() : 1)
            .createdAt(Instant.now())
            .build();
    tripRepository.save(trip);
    saveWaypoints(trip.getId(), entity.getWaypoints());
    return JsonApiResponseEntity.created(trip);
  }

  private void saveWaypoints(String tripId, List<TripWaypointInput> inputs) {
    if (inputs == null || inputs.isEmpty()) {
      return;
    }
    int order = 0;
    for (Object raw : inputs) {
      TripWaypointInput input = coerceWaypointInput(raw);
      if (input == null || input.getLatitude() == null || input.getLongitude() == null) {
        continue;
      }
      Waypoint waypoint =
          Waypoint.builder()
              .id(UUID.randomUUID().toString())
              .tripId(tripId)
              .placeId(input.getPlaceId())
              .sequenceOrder(order++)
              .latitude(input.getLatitude())
              .longitude(input.getLongitude())
              .build();
      waypointRepository.save(waypoint);
    }
  }

  private TripWaypointInput coerceWaypointInput(Object raw) {
    if (raw == null) {
      return null;
    }
    if (raw instanceof TripWaypointInput input) {
      return input;
    }
    if (raw instanceof Map<?, ?> map) {
      return TripWaypointInput.builder()
          .latitude(toDouble(map.get("latitude")))
          .longitude(toDouble(map.get("longitude")))
          .placeId(toStringValue(map.get("placeId")))
          .placeName(toStringValue(map.get("placeName")))
          .build();
    }
    return null;
  }

  private static Double toDouble(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof Number number) {
      return number.doubleValue();
    }
    if (value instanceof String str && !str.isBlank()) {
      return Double.parseDouble(str);
    }
    return null;
  }

  private static String toStringValue(Object value) {
    return value == null ? null : String.valueOf(value);
  }

  @Override
  public JsonApiResponseEntity<Trip> update(JsonApiServiceContext context, Trip entity) {
    String id = context.getPathVariable("id");
    Trip existing =
        tripRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    if (entity.getTitle() != null) existing.setTitle(entity.getTitle());
    if (entity.getStatus() != null) existing.setStatus(entity.getStatus());
    if (entity.getStartPoint() != null) existing.setStartPoint(entity.getStartPoint());
    if (entity.getDestinationRegion() != null) {
      existing.setDestinationRegion(entity.getDestinationRegion());
    }
    if (entity.getDays() != null) existing.setDays(entity.getDays());
    if (entity.getBudgetTier() != null) existing.setBudgetTier(entity.getBudgetTier());
    if (entity.getTravelStyle() != null) existing.setTravelStyle(entity.getTravelStyle());
    if (entity.getGroupSize() != null) existing.setGroupSize(entity.getGroupSize());
    if (entity.getSelectedPlanId() != null) existing.setSelectedPlanId(entity.getSelectedPlanId());
    return JsonApiResponseEntity.of(tripRepository.save(existing));
  }

  @Override
  public JsonApiResponseEntity<Trip> delete(JsonApiServiceContext context, Trip entity) {
    String id = context.getPathVariable("id");
    tripRepository.deleteById(id);
    waypointRepository.deleteByTripId(id);
    itineraryRepository.deleteByTripId(id);
    return JsonApiResponseEntity.noContentTyped();
  }

  @Override
  public JsonApiResponseEntity<Trip> generateItineraries(JsonApiServiceContext context, Trip entity) {
    String id = context.getPathVariable("id");
    Trip trip =
        tripRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    List<Waypoint> waypoints = waypointRepository.findByTripId(id);
    List<Itinerary> variants =
        rulesEngine.generateVariants(trip, waypoints, trip.getGroupSize() != null ? trip.getGroupSize() : 1);
    itineraryAiService.ifPresent(ai -> ai.enrichVariants(trip, waypoints, variants));
    itineraryRepository.deleteByTripId(id);
    for (Itinerary variant : variants) {
      variant.setId(UUID.randomUUID().toString());
      itineraryRepository.save(variant);
    }
    trip.setStatus("PLANS_GENERATED");
    tripRepository.save(trip);
    return JsonApiResponseEntity.of(trip);
  }

  @Override
  public JsonApiResponseEntity<Trip> selectPlan(JsonApiServiceContext context, Trip entity) {
    String id = context.getPathVariable("id");
    Trip trip =
        tripRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    String planId = entity != null ? entity.getSelectedPlanId() : null;
    if (planId == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "selectedPlanId required");
    }
    itineraryRepository.clearSelectedForTrip(id);
    Itinerary selected =
        itineraryRepository
            .findById(planId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not found"));
    selected.setSelected(true);
    itineraryRepository.save(selected);
    trip.setSelectedPlanId(planId);
    trip.setStatus("PLAN_SELECTED");
    return JsonApiResponseEntity.of(tripRepository.save(trip));
  }

  private UserPrincipal currentUser() {
    if (SecurityContextHolder.getContext().getAuthentication() != null
        && SecurityContextHolder.getContext().getAuthentication().getPrincipal()
            instanceof UserPrincipal principal) {
      return principal;
    }
    return null;
  }
}
