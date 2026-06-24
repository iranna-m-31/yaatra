package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.BookingRequest;

public interface BookingRequestService {

  JsonApiResponseEntity<BookingRequest> findAll(
      JsonApiServiceContext context, BookingRequest entity);

  JsonApiResponseEntity<BookingRequest> findById(
      JsonApiServiceContext context, BookingRequest entity);

  JsonApiResponseEntity<BookingRequest> accept(
      JsonApiServiceContext context, BookingRequest entity);

  JsonApiResponseEntity<BookingRequest> decline(
      JsonApiServiceContext context, BookingRequest entity);

  JsonApiResponseEntity<BookingRequest> counter(
      JsonApiServiceContext context, BookingRequest entity);
}
