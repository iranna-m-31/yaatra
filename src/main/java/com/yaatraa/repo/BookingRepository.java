package com.yaatraa.repo;

import static generated.jooq.tables.Bookings.BOOKINGS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Booking;
import generated.jooq.tables.records.BookingsRecord;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {

  private final DSLContext dsl;

  public BookingRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Booking> findById(String id) {
    return dsl.selectFrom(BOOKINGS).where(BOOKINGS.ID.eq(id)).fetchOptional(RecordMappers::toBooking);
  }

  public Optional<Booking> findByTripId(String tripId) {
    return dsl.selectFrom(BOOKINGS)
        .where(BOOKINGS.TRIP_ID.eq(tripId))
        .fetchOptional(RecordMappers::toBooking);
  }

  public List<Booking> findAll(Pagination pagination) {
    return dsl.selectFrom(BOOKINGS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toBooking);
  }

  public List<Booking> findByUserId(String userId, Pagination pagination) {
    return dsl.selectFrom(BOOKINGS)
        .where(BOOKINGS.USER_ID.eq(userId))
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toBooking);
  }

  public Booking save(Booking booking) {
    if (findById(booking.getId()).isPresent()) {
      dsl.update(BOOKINGS)
          .set(BOOKINGS.TRIP_ID, booking.getTripId())
          .set(BOOKINGS.USER_ID, booking.getUserId())
          .set(BOOKINGS.STATUS, booking.getStatus())
          .set(BOOKINGS.TRAVEL_START_DATE, RecordMappers.toOffsetDateTime(booking.getTravelStartDate()))
          .set(BOOKINGS.CONFIRMED_AT, RecordMappers.toOffsetDateTime(booking.getConfirmedAt()))
          .set(BOOKINGS.ITINERARY_PDF_URL, booking.getItineraryPdfUrl())
          .where(BOOKINGS.ID.eq(booking.getId()))
          .execute();
    } else {
      BookingsRecord record = dsl.newRecord(BOOKINGS);
      record.setId(booking.getId());
      record.setTripId(booking.getTripId());
      record.setUserId(booking.getUserId());
      record.setStatus(booking.getStatus());
      record.setTravelStartDate(RecordMappers.toOffsetDateTime(booking.getTravelStartDate()));
      record.setConfirmedAt(RecordMappers.toOffsetDateTime(booking.getConfirmedAt()));
      record.setItineraryPdfUrl(booking.getItineraryPdfUrl());
      record.insert();
    }
    return booking;
  }
}
