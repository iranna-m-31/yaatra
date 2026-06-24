package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.Cancellation;

public interface CancellationService {

  JsonApiResponseEntity<Cancellation> findAll(JsonApiServiceContext context, Cancellation entity);

  JsonApiResponseEntity<Cancellation> findById(JsonApiServiceContext context, Cancellation entity);

  JsonApiResponseEntity<Cancellation> create(JsonApiServiceContext context, Cancellation entity);
}
