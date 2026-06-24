package com.yaatraa.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

@Service
public class E2eCatalogSeeder {

  private final DSLContext dsl;

  public E2eCatalogSeeder(DSLContext dsl) {
    this.dsl = dsl;
  }

  public void reseedCatalogIfEmpty() {
    Integer regionCount = dsl.selectCount().from(DSL.table("regions")).fetchOne(0, Integer.class);
    Integer placeCount = dsl.selectCount().from(DSL.table("places")).fetchOne(0, Integer.class);
    if (regionCount != null && regionCount > 0 && placeCount != null && placeCount > 0) {
      return;
    }
    try {
      String sql =
          StreamUtils.copyToString(
              new ClassPathResource("db/e2e-catalog-reseed.sql").getInputStream(),
              StandardCharsets.UTF_8);
      for (String part : sql.split(";")) {
        String trimmed = part.trim();
        if (!trimmed.isEmpty()) {
          dsl.execute(trimmed);
        }
      }
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to load e2e catalog reseed SQL", ex);
    }
  }
}
