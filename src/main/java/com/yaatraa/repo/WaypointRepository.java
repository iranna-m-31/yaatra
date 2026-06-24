package com.yaatraa.repo;

import static generated.jooq.tables.Waypoints.WAYPOINTS;

import com.yaatraa.model.Waypoint;
import generated.jooq.tables.records.WaypointsRecord;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class WaypointRepository {

  private final DSLContext dsl;

  public WaypointRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Waypoint> findById(String id) {
    return dsl.selectFrom(WAYPOINTS)
        .where(WAYPOINTS.ID.eq(id))
        .fetchOptional(RecordMappers::toWaypoint);
  }

  public List<Waypoint> findByTripId(String tripId) {
    return dsl.selectFrom(WAYPOINTS)
        .where(WAYPOINTS.TRIP_ID.eq(tripId))
        .orderBy(WAYPOINTS.SEQUENCE_ORDER.asc())
        .fetch(RecordMappers::toWaypoint);
  }

  public Waypoint save(Waypoint waypoint) {
    if (findById(waypoint.getId()).isPresent()) {
      dsl.update(WAYPOINTS)
          .set(WAYPOINTS.TRIP_ID, waypoint.getTripId())
          .set(WAYPOINTS.PLACE_ID, waypoint.getPlaceId())
          .set(WAYPOINTS.SEQUENCE_ORDER, waypoint.getSequenceOrder())
          .set(WAYPOINTS.LATITUDE, waypoint.getLatitude())
          .set(WAYPOINTS.LONGITUDE, waypoint.getLongitude())
          .where(WAYPOINTS.ID.eq(waypoint.getId()))
          .execute();
    } else {
      WaypointsRecord record = dsl.newRecord(WAYPOINTS);
      record.setId(waypoint.getId());
      record.setTripId(waypoint.getTripId());
      record.setPlaceId(waypoint.getPlaceId());
      record.setSequenceOrder(waypoint.getSequenceOrder());
      record.setLatitude(waypoint.getLatitude());
      record.setLongitude(waypoint.getLongitude());
      record.insert();
    }
    return waypoint;
  }

  public void deleteByTripId(String tripId) {
    dsl.deleteFrom(WAYPOINTS).where(WAYPOINTS.TRIP_ID.eq(tripId)).execute();
  }

  public void deleteById(String id) {
    dsl.deleteFrom(WAYPOINTS).where(WAYPOINTS.ID.eq(id)).execute();
  }
}
