package com.yaatraa.repo;

import static generated.jooq.tables.Cancellations.CANCELLATIONS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Cancellation;
import generated.jooq.tables.records.CancellationsRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class CancellationRepository {

  private final DSLContext dsl;

  public CancellationRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Cancellation> findById(String id) {
    return dsl.selectFrom(CANCELLATIONS)
        .where(CANCELLATIONS.ID.eq(id))
        .fetchOptional(RecordMappers::toCancellation);
  }

  public Optional<Cancellation> findByBookingId(String bookingId) {
    return dsl.selectFrom(CANCELLATIONS)
        .where(CANCELLATIONS.BOOKING_ID.eq(bookingId))
        .fetchOptional(RecordMappers::toCancellation);
  }

  public List<Cancellation> findAll(Pagination pagination) {
    return dsl.selectFrom(CANCELLATIONS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toCancellation);
  }

  public Cancellation save(Cancellation cancellation) {
    if (findById(cancellation.getId()).isPresent()) {
      dsl.update(CANCELLATIONS)
          .set(CANCELLATIONS.BOOKING_ID, cancellation.getBookingId())
          .set(CANCELLATIONS.REASON, cancellation.getReason())
          .set(CANCELLATIONS.REFUND_POLICY, cancellation.getRefundPolicy())
          .set(CANCELLATIONS.STATUS, cancellation.getStatus())
          .set(CANCELLATIONS.CANCELLED_AT, RecordMappers.toOffsetDateTime(cancellation.getCancelledAt()))
          .where(CANCELLATIONS.ID.eq(cancellation.getId()))
          .execute();
    } else {
      CancellationsRecord record = dsl.newRecord(CANCELLATIONS);
      record.setId(cancellation.getId());
      record.setBookingId(cancellation.getBookingId());
      record.setReason(cancellation.getReason());
      record.setRefundPolicy(cancellation.getRefundPolicy());
      record.setStatus(cancellation.getStatus());
      record.setCancelledAt(
          RecordMappers.toOffsetDateTime(
              cancellation.getCancelledAt() != null
                  ? cancellation.getCancelledAt()
                  : Instant.now()));
      record.insert();
    }
    return cancellation;
  }
}
