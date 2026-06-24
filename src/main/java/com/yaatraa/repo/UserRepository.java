package com.yaatraa.repo;

import static generated.jooq.tables.Users.USERS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.User;
import generated.jooq.tables.records.UsersRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

  private final DSLContext dsl;

  public UserRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<User> findById(String id) {
    return dsl.selectFrom(USERS).where(USERS.ID.eq(id)).fetchOptional(RecordMappers::toUser);
  }

  public Optional<User> findByEmail(String email) {
    return dsl.selectFrom(USERS)
        .where(USERS.EMAIL.eq(email))
        .fetchOptional(RecordMappers::toUser);
  }

  public List<User> findAll(Pagination pagination) {
    return dsl.selectFrom(USERS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toUser);
  }

  public long count() {
    return JooqSupport.count(dsl, USERS);
  }

  public User save(User user) {
    if (findById(user.getId()).isPresent()) {
      dsl.update(USERS)
          .set(USERS.EMAIL, user.getEmail())
          .set(USERS.PASSWORD_HASH, user.getPasswordHash())
          .set(USERS.ROLE, user.getRole())
          .set(USERS.DISPLAY_NAME, user.getDisplayName())
          .set(USERS.EMAIL_VERIFIED, user.isEmailVerified())
          .where(USERS.ID.eq(user.getId()))
          .execute();
    } else {
      UsersRecord record = dsl.newRecord(USERS);
      record.setId(user.getId());
      record.setEmail(user.getEmail());
      record.setPasswordHash(user.getPasswordHash());
      record.setRole(user.getRole());
      record.setDisplayName(user.getDisplayName());
      record.setEmailVerified(user.isEmailVerified());
      record.setCreatedAt(
          RecordMappers.toOffsetDateTime(
              user.getCreatedAt() != null ? user.getCreatedAt() : Instant.now()));
      record.insert();
    }
    return user;
  }

  public void deleteById(String id) {
    dsl.deleteFrom(USERS).where(USERS.ID.eq(id)).execute();
  }
}
