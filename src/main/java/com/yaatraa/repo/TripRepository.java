package com.yaatraa.repo;

import static generated.jooq.tables.Trips.TRIPS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Trip;
import generated.jooq.tables.records.TripsRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class TripRepository {

  private final DSLContext dsl;

  public TripRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Trip> findById(String id) {
    return dsl.selectFrom(TRIPS).where(TRIPS.ID.eq(id)).fetchOptional(RecordMappers::toTrip);
  }

  public List<Trip> findAll(Pagination pagination) {
    return dsl.selectFrom(TRIPS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toTrip);
  }

  public List<Trip> findByUserId(String userId, Pagination pagination) {
    return dsl.selectFrom(TRIPS)
        .where(TRIPS.USER_ID.eq(userId))
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toTrip);
  }

  public long count() {
    return JooqSupport.count(dsl, TRIPS);
  }

  public Trip save(Trip trip) {
    if (findById(trip.getId()).isPresent()) {
      dsl.update(TRIPS)
          .set(TRIPS.USER_ID, trip.getUserId())
          .set(TRIPS.TITLE, trip.getTitle())
          .set(TRIPS.STATUS, trip.getStatus())
          .set(TRIPS.START_POINT, trip.getStartPoint())
          .set(TRIPS.DESTINATION_REGION, trip.getDestinationRegion())
          .set(TRIPS.DAYS, trip.getDays())
          .set(TRIPS.BUDGET_TIER, trip.getBudgetTier())
          .set(TRIPS.TRAVEL_STYLE, trip.getTravelStyle())
          .set(TRIPS.GROUP_SIZE, trip.getGroupSize())
          .set(TRIPS.SELECTED_PLAN_ID, trip.getSelectedPlanId())
          .where(TRIPS.ID.eq(trip.getId()))
          .execute();
    } else {
      TripsRecord record = dsl.newRecord(TRIPS);
      record.setId(trip.getId());
      record.setUserId(trip.getUserId());
      record.setTitle(trip.getTitle());
      record.setStatus(trip.getStatus());
      record.setStartPoint(trip.getStartPoint());
      record.setDestinationRegion(trip.getDestinationRegion());
      record.setDays(trip.getDays());
      record.setBudgetTier(trip.getBudgetTier());
      record.setTravelStyle(trip.getTravelStyle());
      record.setGroupSize(trip.getGroupSize());
      record.setSelectedPlanId(trip.getSelectedPlanId());
      record.setCreatedAt(
          RecordMappers.toOffsetDateTime(
              trip.getCreatedAt() != null ? trip.getCreatedAt() : Instant.now()));
      record.insert();
    }
    return trip;
  }

  public void deleteById(String id) {
    dsl.deleteFrom(TRIPS).where(TRIPS.ID.eq(id)).execute();
  }
}
