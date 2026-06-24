package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Booking;
import com.yaatraa.model.Trip;

public interface AtomicTripService {

  JsonApiResponseEntity<Booking> confirm(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> confirmTrip(JsonApiServiceContext context, Trip entity);

  JsonApiResponseEntity<Booking> partialConfirm(JsonApiServiceContext context, Booking entity);

  JsonApiResponseEntity<Booking> cancel(JsonApiServiceContext context, Booking entity);
}
