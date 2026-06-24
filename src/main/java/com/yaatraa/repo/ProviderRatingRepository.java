package com.yaatraa.repo;

import java.time.Instant;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

@Repository
public class ProviderRatingRepository {

  private final DSLContext dsl;

  public ProviderRatingRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public void save(
      String id,
      String providerId,
      String userId,
      String bookingId,
      int score,
      String comment,
      Instant createdAt) {
    dsl.insertInto(DSL.table("provider_ratings"))
        .columns(
            DSL.field("id"),
            DSL.field("provider_id"),
            DSL.field("user_id"),
            DSL.field("booking_id"),
            DSL.field("score"),
            DSL.field("comment"),
            DSL.field("created_at"))
        .values(id, providerId, userId, bookingId, score, comment, createdAt)
        .execute();
  }

  public double averageScore(String providerId) {
    Double avg =
        dsl.select(DSL.avg(DSL.field("score", Integer.class)))
            .from(DSL.table("provider_ratings"))
            .where(DSL.field("provider_id", String.class).eq(providerId))
            .fetchOne(0, Double.class);
    return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
  }

  public long countByProvider(String providerId) {
    Long count =
        dsl.selectCount()
            .from(DSL.table("provider_ratings"))
            .where(DSL.field("provider_id", String.class).eq(providerId))
            .fetchOne(0, Long.class);
    return count != null ? count : 0L;
  }
}
