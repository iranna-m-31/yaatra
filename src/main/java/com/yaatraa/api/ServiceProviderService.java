package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.ServiceProvider;

public interface ServiceProviderService {

  JsonApiResponseEntity<ServiceProvider> findAll(
      JsonApiServiceContext context, ServiceProvider entity);

  JsonApiResponseEntity<ServiceProvider> findById(
      JsonApiServiceContext context, ServiceProvider entity);

  JsonApiResponseEntity<ServiceProvider> create(
      JsonApiServiceContext context, ServiceProvider entity);

  JsonApiResponseEntity<ServiceProvider> update(
      JsonApiServiceContext context, ServiceProvider entity);

  JsonApiResponseEntity<ServiceProvider> delete(
      JsonApiServiceContext context, ServiceProvider entity);
}
