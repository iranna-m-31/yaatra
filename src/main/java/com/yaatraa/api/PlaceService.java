package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Place;

public interface PlaceService {

  JsonApiResponseEntity<Place> findAll(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> findById(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> create(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> update(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> delete(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> findNearby(JsonApiServiceContext context, Place entity);

  JsonApiResponseEntity<Place> findMissedPlaces(JsonApiServiceContext context, Place entity);
}
