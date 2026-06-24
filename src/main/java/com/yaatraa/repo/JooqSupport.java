package com.yaatraa.repo;

import com.jsonapi.openapi.context.Pagination;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Table;
import org.jooq.impl.DSL;

final class JooqSupport {

  private JooqSupport() {}

  static int limit(Pagination pagination) {
    return pagination != null && pagination.limit() != null ? pagination.limit() : 10;
  }

  static int offset(Pagination pagination) {
    return pagination != null && pagination.offset() != null ? pagination.offset() : 0;
  }

  static long count(DSLContext dsl, Table<?> table) {
    Long total = dsl.selectCount().from(table).fetchOne(0, Long.class);
    return total != null ? total : 0L;
  }

  static Field<Double> haversineKm(
      double lat, double lon, Field<Double> latitude, Field<Double> longitude) {
    return DSL.field(
        "(6371 * acos(cos(radians({0})) * cos(radians({1})) * cos(radians({2}) - radians({3})) + sin(radians({0})) * sin(radians({1}))))",
        Double.class,
        DSL.val(lat),
        latitude,
        longitude,
        DSL.val(lon));
  }
}
