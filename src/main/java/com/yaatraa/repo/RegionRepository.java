package com.yaatraa.repo;

import com.yaatraa.model.Region;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

@Repository
public class RegionRepository {

  private final DSLContext dsl;

  public RegionRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public List<Region> findAll() {
    return findAll(null);
  }

  public List<Region> findAll(String status) {
    var select =
        dsl.select(
            DSL.field("id", String.class),
            DSL.field("name", String.class),
            DSL.field("state", String.class),
            DSL.field("centroid_lat", Double.class),
            DSL.field("centroid_lng", Double.class),
            DSL.field("default_radius_km", Double.class),
            DSL.field("status", String.class))
            .from(DSL.table("regions"));
    if (status != null && !status.isBlank()) {
      return select
          .where(DSL.field("status", String.class).eq(status))
          .orderBy(DSL.field("state"), DSL.field("name"))
          .fetch(this::map);
    }
    return select.orderBy(DSL.field("state"), DSL.field("name")).fetch(this::map);
  }

  public List<Region> findByState(String state) {
    return findByState(state, null);
  }

  public List<Region> findByState(String state, String status) {
    var condition = DSL.field("state", String.class).eq(state);
    if (status != null && !status.isBlank()) {
      condition = condition.and(DSL.field("status", String.class).eq(status));
    }
    return dsl.select(
            DSL.field("id", String.class),
            DSL.field("name", String.class),
            DSL.field("state", String.class),
            DSL.field("centroid_lat", Double.class),
            DSL.field("centroid_lng", Double.class),
            DSL.field("default_radius_km", Double.class),
            DSL.field("status", String.class))
        .from(DSL.table("regions"))
        .where(condition)
        .orderBy(DSL.field("name"))
        .fetch(this::map);
  }

  public List<String> findLiveRegionNames() {
    return dsl.select(DSL.field("name", String.class))
        .from(DSL.table("regions"))
        .where(DSL.field("status", String.class).eq("LIVE"))
        .orderBy(DSL.field("name"))
        .fetch(DSL.field("name", String.class));
  }

  public Optional<Region> findById(String id) {
    return dsl.select(
            DSL.field("id", String.class),
            DSL.field("name", String.class),
            DSL.field("state", String.class),
            DSL.field("centroid_lat", Double.class),
            DSL.field("centroid_lng", Double.class),
            DSL.field("default_radius_km", Double.class),
            DSL.field("status", String.class))
        .from(DSL.table("regions"))
        .where(DSL.field("id", String.class).eq(id))
        .fetchOptional(this::map);
  }

  public Optional<Region> findByName(String name) {
    return dsl.select(
            DSL.field("id", String.class),
            DSL.field("name", String.class),
            DSL.field("state", String.class),
            DSL.field("centroid_lat", Double.class),
            DSL.field("centroid_lng", Double.class),
            DSL.field("default_radius_km", Double.class),
            DSL.field("status", String.class))
        .from(DSL.table("regions"))
        .where(DSL.field("name", String.class).eq(name))
        .fetchOptional(this::map);
  }

  public List<String> findDistinctStates() {
    return dsl.selectDistinct(DSL.field("state", String.class))
        .from(DSL.table("regions"))
        .orderBy(DSL.field("state"))
        .fetch(DSL.field("state", String.class));
  }

  public Region save(Region region) {
    if (findById(region.getId()).isPresent()) {
      dsl.update(DSL.table("regions"))
          .set(DSL.field("name"), region.getName())
          .set(DSL.field("state"), region.getState())
          .set(DSL.field("centroid_lat"), region.getCentroidLat())
          .set(DSL.field("centroid_lng"), region.getCentroidLng())
          .set(DSL.field("default_radius_km"), region.getDefaultRadiusKm())
          .set(DSL.field("status"), region.getStatus() != null ? region.getStatus() : "LIVE")
          .where(DSL.field("id", String.class).eq(region.getId()))
          .execute();
    } else {
      dsl.insertInto(DSL.table("regions"))
          .columns(
              DSL.field("id"),
              DSL.field("name"),
              DSL.field("state"),
              DSL.field("centroid_lat"),
              DSL.field("centroid_lng"),
              DSL.field("default_radius_km"),
              DSL.field("status"))
          .values(
              region.getId(),
              region.getName(),
              region.getState(),
              region.getCentroidLat(),
              region.getCentroidLng(),
              region.getDefaultRadiusKm(),
              region.getStatus() != null ? region.getStatus() : "PREVIEW")
          .execute();
    }
    return region;
  }

  public void deleteById(String id) {
    dsl.deleteFrom(DSL.table("regions")).where(DSL.field("id", String.class).eq(id)).execute();
  }

  private Region map(Record record) {
    return Region.builder()
        .id(record.get("id", String.class))
        .name(record.get("name", String.class))
        .state(record.get("state", String.class))
        .centroidLat(record.get("centroid_lat", Double.class))
        .centroidLng(record.get("centroid_lng", Double.class))
        .defaultRadiusKm(record.get("default_radius_km", Double.class))
        .status(record.get("status", String.class))
        .build();
  }
}
