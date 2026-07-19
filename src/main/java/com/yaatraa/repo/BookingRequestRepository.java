package com.yaatraa.repo;

import static generated.jooq.tables.BookingRequests.BOOKING_REQUESTS;
import static generated.jooq.tables.ServiceProviders.SERVICE_PROVIDERS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.BookingRequest;
import generated.jooq.tables.records.BookingRequestsRecord;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRequestRepository {

  private final DSLContext dsl;

  public BookingRequestRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<BookingRequest> findById(String id) {
    return dsl.selectFrom(BOOKING_REQUESTS)
        .where(BOOKING_REQUESTS.ID.eq(id))
        .fetchOptional(RecordMappers::toBookingRequest);
  }

  public List<BookingRequest> findByBookingId(String bookingId) {
    return dsl.selectFrom(BOOKING_REQUESTS)
        .where(BOOKING_REQUESTS.BOOKING_ID.eq(bookingId))
        .fetch(RecordMappers::toBookingRequest);
  }

  public List<BookingRequest> findByProviderId(String providerId, Pagination pagination) {
    return dsl.selectFrom(BOOKING_REQUESTS)
        .where(BOOKING_REQUESTS.PROVIDER_ID.eq(providerId))
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toBookingRequest);
  }

  public List<BookingRequest> findAll(Pagination pagination) {
    return dsl.selectFrom(BOOKING_REQUESTS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toBookingRequest);
  }

  public List<BookingRequest> findByProviderUserId(String userId, Pagination pagination) {
    return dsl.select(BOOKING_REQUESTS.fields())
        .from(BOOKING_REQUESTS)
        .join(SERVICE_PROVIDERS)
        .on(SERVICE_PROVIDERS.ID.eq(BOOKING_REQUESTS.PROVIDER_ID))
        .where(SERVICE_PROVIDERS.USER_ID.eq(userId))
        .orderBy(BOOKING_REQUESTS.SLA_DEADLINE.asc().nullsLast())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(record -> RecordMappers.toBookingRequest(record.into(BOOKING_REQUESTS)));
  }

  public List<BookingRequest> findByProviderIdAndDateRange(String providerId, LocalDate startDate, LocalDate endDate) {
    OffsetDateTime start = startDate.atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toOffsetDateTime();
    OffsetDateTime end = endDate.plusDays(1).atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toOffsetDateTime();
    return dsl.selectFrom(BOOKING_REQUESTS)
        .where(BOOKING_REQUESTS.PROVIDER_ID.eq(providerId))
        .and(BOOKING_REQUESTS.CREATED_AT.ge(start))
        .and(BOOKING_REQUESTS.CREATED_AT.le(end))
        .fetch(RecordMappers::toBookingRequest);
  }

  public BookingRequest save(BookingRequest request) {
    if (findById(request.getId()).isPresent()) {
      dsl.update(BOOKING_REQUESTS)
          .set(BOOKING_REQUESTS.BOOKING_ID, request.getBookingId())
          .set(BOOKING_REQUESTS.PROVIDER_ID, request.getProviderId())
          .set(BOOKING_REQUESTS.CATEGORY, request.getCategory())
          .set(BOOKING_REQUESTS.STATUS, request.getStatus())
          .set(
              BOOKING_REQUESTS.OFFERED_PRICE,
              request.getOfferedPrice() != null ? request.getOfferedPrice() : BigDecimal.ZERO)
          .set(BOOKING_REQUESTS.SLA_DEADLINE, RecordMappers.toOffsetDateTime(request.getSlaDeadline()))
          .set(BOOKING_REQUESTS.RESPONDED_AT, RecordMappers.toOffsetDateTime(request.getRespondedAt()))
          .where(BOOKING_REQUESTS.ID.eq(request.getId()))
          .execute();
    } else {
      BookingRequestsRecord record = dsl.newRecord(BOOKING_REQUESTS);
      record.setId(request.getId());
      record.setBookingId(request.getBookingId());
      record.setProviderId(request.getProviderId());
      record.setCategory(request.getCategory());
      record.setStatus(request.getStatus());
      record.setOfferedPrice(
          request.getOfferedPrice() != null ? request.getOfferedPrice() : BigDecimal.ZERO);
      record.setSlaDeadline(RecordMappers.toOffsetDateTime(request.getSlaDeadline()));
      record.setRespondedAt(RecordMappers.toOffsetDateTime(request.getRespondedAt()));
      record.insert();
    }
    return request;
  }
}
