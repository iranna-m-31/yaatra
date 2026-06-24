package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.ItineraryService;
import com.yaatraa.model.Itinerary;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.TripRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("itineraryService")
public class ItineraryServiceImpl implements ItineraryService {

  private final ItineraryRepository itineraryRepository;
  private final TripRepository tripRepository;

  public ItineraryServiceImpl(ItineraryRepository itineraryRepository, TripRepository tripRepository) {
    this.itineraryRepository = itineraryRepository;
    this.tripRepository = tripRepository;
  }

  @Override
  public JsonApiResponseEntity<Itinerary> findAll(JsonApiServiceContext context, Itinerary entity) {
    List<Itinerary> itineraries = itineraryRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount((long) itineraries.size());
    return JsonApiResponseEntity.ofMany(itineraries, meta);
  }

  @Override
  public JsonApiResponseEntity<Itinerary> findById(JsonApiServiceContext context, Itinerary entity) {
    Itinerary itinerary =
        itineraryRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Itinerary not found"));
    return JsonApiResponseEntity.of(itinerary);
  }

  @Override
  public JsonApiResponseEntity<Itinerary> findByTrip(JsonApiServiceContext context, Itinerary entity) {
    String tripId = context.getPathVariable("tripId");
    if (tripId == null && entity != null) {
      tripId = entity.getTripId();
    }
    List<Itinerary> itineraries = itineraryRepository.findByTripId(tripId);
    return JsonApiResponseEntity.ofMany(itineraries);
  }

  @Override
  public JsonApiResponseEntity<Itinerary> selectPlan(JsonApiServiceContext context, Itinerary entity) {
    Itinerary itinerary =
        itineraryRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Itinerary not found"));
    itineraryRepository.clearSelectedForTrip(itinerary.getTripId());
    itinerary.setSelected(true);
    itineraryRepository.save(itinerary);
    tripRepository
        .findById(itinerary.getTripId())
        .ifPresent(
            trip -> {
              trip.setSelectedPlanId(itinerary.getId());
              trip.setStatus("PLAN_SELECTED");
              tripRepository.save(trip);
            });
    return JsonApiResponseEntity.of(itinerary);
  }
}
