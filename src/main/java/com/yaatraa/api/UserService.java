package com.yaatraa.api;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.model.User;

public interface UserService {

  JsonApiResponseEntity<User> findAll(JsonApiServiceContext context, User entity);

  JsonApiResponseEntity<User> findById(JsonApiServiceContext context, User entity);

  JsonApiResponseEntity<User> create(JsonApiServiceContext context, User entity);

  JsonApiResponseEntity<User> update(JsonApiServiceContext context, User entity);

  JsonApiResponseEntity<User> register(JsonApiServiceContext context, User entity);
}
