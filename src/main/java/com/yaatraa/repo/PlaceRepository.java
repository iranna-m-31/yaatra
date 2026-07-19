package com.yaatraa.repo;

import static generated.jooq.tables.Places.PLACES;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Place;
import generated.jooq.tables.records.PlacesRecord;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class PlaceRepository {

  private final DSLContext dsl;

  public PlaceRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Place> findById(String id) {
    return dsl.selectFrom(PLACES).where(PLACES.ID.eq(id)).fetchOptional(RecordMappers::toPlace);
  }

  public List<Place> findAll(Pagination pagination) {
    return dsl.selectFrom(PLACES)
        .orderBy(PLACES.REGION.asc(), PLACES.NAME.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toPlace);
  }

  public List<Place> findByRegions(List<String> regions, Pagination pagination) {
    if (regions == null || regions.isEmpty()) {
      return List.of();
    }
    return dsl.selectFrom(PLACES)
        .where(PLACES.REGION.in(regions))
        .orderBy(PLACES.REGION.asc(), PLACES.NAME.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toPlace);
  }

  public List<Place> findByRegion(String region, Pagination pagination) {
    return dsl.selectFrom(PLACES)
        .where(PLACES.REGION.eq(region))
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toPlace);
  }

  public List<Place> findNearby(double lat, double lon, double radiusKm, Pagination pagination) {
    var distance = JooqSupport.haversineKm(lat, lon, PLACES.LATITUDE, PLACES.LONGITUDE);
    return dsl.selectFrom(PLACES)
        .where(distance.le(radiusKm))
        .orderBy(PLACES.POPULARITY_SCORE.desc().nullsLast())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toPlace);
  }

  public List<Place> findMissedAlongRoute(
      double lat, double lon, double radiusKm, List<String> excludeIds, Pagination pagination) {
    var distance = JooqSupport.haversineKm(lat, lon, PLACES.LATITUDE, PLACES.LONGITUDE);
    var condition = distance.le(radiusKm);
    if (excludeIds != null && !excludeIds.isEmpty()) {
      condition = condition.and(PLACES.ID.notIn(excludeIds));
    }
    return dsl.selectFrom(PLACES)
        .where(condition)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toPlace);
  }

  public long count() {
    return JooqSupport.count(dsl, PLACES);
  }

  public Place save(Place place) {
    if (findById(place.getId()).isPresent()) {
      dsl.update(PLACES)
          .set(PLACES.NAME, place.getName())
          .set(PLACES.CATEGORY, place.getCategory())
          .set(PLACES.REGION, place.getRegion())
          .set(PLACES.LATITUDE, place.getLatitude())
          .set(PLACES.LONGITUDE, place.getLongitude())
          .set(PLACES.ENTRY_FEE, place.getEntryFee() != null ? place.getEntryFee() : BigDecimal.ZERO)
          .set(PLACES.POPULARITY_SCORE, place.getPopularityScore())
          .set(PLACES.DESCRIPTION, place.getDescription())
          .set(PLACES.TICKET_REQUIRED, place.getTicketRequired())
          .set(PLACES.TICKET_AUTHORITY, place.getTicketAuthority())
          .set(PLACES.TICKET_BOOKING_URL, place.getTicketBookingUrl())
          .set(PLACES.TICKET_AVAILABILITY, place.getTicketAvailability())
          .set(PLACES.SOURCE, place.getSource())
          .set(PLACES.LAST_SYNCED_AT, place.getLastSyncedAt())
          .set(PLACES.DEPRECATED, place.getDeprecated() != null ? place.getDeprecated() : false)
          .set(PLACES.SYNC_STATUS, place.getSyncStatus())
          .where(PLACES.ID.eq(place.getId()))
          .execute();
    } else {
      PlacesRecord record = dsl.newRecord(PLACES);
      record.setId(place.getId());
      record.setName(place.getName());
      record.setCategory(place.getCategory());
      record.setRegion(place.getRegion());
      record.setLatitude(place.getLatitude());
      record.setLongitude(place.getLongitude());
      record.setEntryFee(place.getEntryFee() != null ? place.getEntryFee() : BigDecimal.ZERO);
      record.setPopularityScore(place.getPopularityScore());
      record.setDescription(place.getDescription());
      record.setTicketRequired(place.getTicketRequired());
      record.setTicketAuthority(place.getTicketAuthority());
      record.setTicketBookingUrl(place.getTicketBookingUrl());
      record.setTicketAvailability(
          place.getTicketAvailability() != null ? place.getTicketAvailability() : "NOT_APPLICABLE");
      record.setSource(place.getSource());
      record.setLastSyncedAt(place.getLastSyncedAt());
      record.setDeprecated(place.getDeprecated() != null ? place.getDeprecated() : false);
      record.setSyncStatus(place.getSyncStatus());
      record.insert();
    }
    return place;
  }

  public void deleteById(String id) {
    dsl.deleteFrom(PLACES).where(PLACES.ID.eq(id)).execute();
  }
}
