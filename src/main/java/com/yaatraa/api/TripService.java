package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Trip;

public interface TripService {

  JsonApiResponseEntity<Trip> findAll(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> findById(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> create(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> update(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> delete(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> generateItineraries(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Trip> selectPlan(JsonApiServiceContext context, Trip entity);
}
