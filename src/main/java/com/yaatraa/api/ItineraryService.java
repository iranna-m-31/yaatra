package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Itinerary;

public interface ItineraryService {

  JsonApiResponseEntity<Itinerary> findAll(JsonApiServiceContext context, Itinerary entity);

  JsonApiResponseEntity<Itinerary> findById(JsonApiServiceContext context, Itinerary entity);

  JsonApiResponseEntity<Itinerary> findByTrip(JsonApiServiceContext context, Itinerary entity);

  JsonApiResponseEntity<Itinerary> selectPlan(JsonApiServiceContext context, Itinerary entity);
}
