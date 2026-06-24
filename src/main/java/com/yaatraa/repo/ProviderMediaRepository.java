package com.yaatraa.repo;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

@Repository
public class ProviderMediaRepository {

  private final DSLContext dsl;

  public ProviderMediaRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public void save(String id, String providerId, String mediaType, String url, Instant createdAt) {
    dsl.insertInto(DSL.table("provider_media"))
        .columns(
            DSL.field("id"),
            DSL.field("provider_id"),
            DSL.field("media_type"),
            DSL.field("url"),
            DSL.field("sort_order"),
            DSL.field("created_at"))
        .values(id, providerId, mediaType, url, 0, createdAt)
        .execute();
  }

  public List<Map<String, Object>> findByProviderId(String providerId) {
    return dsl.select(
            DSL.field("id", String.class),
            DSL.field("media_type", String.class),
            DSL.field("url", String.class))
        .from(DSL.table("provider_media"))
        .where(DSL.field("provider_id", String.class).eq(providerId))
        .orderBy(DSL.field("sort_order"), DSL.field("created_at"))
        .fetch(
            record -> {
              Map<String, Object> m = new LinkedHashMap<>();
              m.put("id", record.get("id", String.class));
              m.put("mediaType", record.get("media_type", String.class));
              m.put("url", record.get("url", String.class));
              return m;
            });
  }
}
