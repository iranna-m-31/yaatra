package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Booking;

public interface BookingService {

  JsonApiResponseEntity<Booking> findAll(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> findById(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> create(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> update(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> dispatch(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> partialConfirm(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> cancel(JsonApiServiceContext context, Booking entity);
}
