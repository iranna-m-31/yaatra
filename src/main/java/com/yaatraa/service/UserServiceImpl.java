package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.UserService;
import com.yaatraa.model.User;
import com.yaatraa.repo.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("userService")
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;

  public UserServiceImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public JsonApiResponseEntity<User> findAll(JsonApiServiceContext context, User entity) {
    List<User> users = userRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount(userRepository.count());
    return JsonApiResponseEntity.ofMany(users, meta);
  }

  @Override
  public JsonApiResponseEntity<User> findById(JsonApiServiceContext context, User entity) {
    User user =
        userRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    user.setPasswordHash(null);
    return JsonApiResponseEntity.of(user);
  }

  @Override
  public JsonApiResponseEntity<User> create(JsonApiServiceContext context, User entity) {
    throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST, "Use /api/auth/register to create users");
  }

  @Override
  public JsonApiResponseEntity<User> register(JsonApiServiceContext context, User entity) {
    throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST, "Use /api/auth/register to create users");
  }

  @Override
  public JsonApiResponseEntity<User> update(JsonApiServiceContext context, User entity) {
    User existing =
        userRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    if (entity.getDisplayName() != null) existing.setDisplayName(entity.getDisplayName());
    if (entity.getRole() != null) existing.setRole(entity.getRole());
    existing.setEmailVerified(entity.isEmailVerified());
    User saved = userRepository.save(existing);
    saved.setPasswordHash(null);
    return JsonApiResponseEntity.of(saved);
  }
}
