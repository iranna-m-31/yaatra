package com.yaatraa.repo;

import static generated.jooq.tables.ProviderAvailability.PROVIDER_AVAILABILITY;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.ProviderAvailability;
import generated.jooq.tables.records.ProviderAvailabilityRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class ProviderAvailabilityRepository {

    private final DSLContext dsl;

    public ProviderAvailabilityRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<ProviderAvailability> findById(String id) {
        return dsl.selectFrom(PROVIDER_AVAILABILITY)
            .where(PROVIDER_AVAILABILITY.ID.eq(id))
            .fetchOptional(RecordMappers::toProviderAvailability);
    }

    public List<ProviderAvailability> findByProviderIdAndDateRange(
            String providerId, LocalDate startDate, LocalDate endDate, Pagination pagination) {
        return dsl.selectFrom(PROVIDER_AVAILABILITY)
            .where(PROVIDER_AVAILABILITY.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_AVAILABILITY.DATE.between(startDate, endDate))
            .orderBy(PROVIDER_AVAILABILITY.DATE.asc(), PROVIDER_AVAILABILITY.START_TIME.asc())
            .limit(JooqSupport.limit(pagination))
            .offset(JooqSupport.offset(pagination))
            .fetch(RecordMappers::toProviderAvailability);
    }

    public List<ProviderAvailability> findByProviderIdAndDate(String providerId, LocalDate date) {
        return dsl.selectFrom(PROVIDER_AVAILABILITY)
            .where(PROVIDER_AVAILABILITY.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_AVAILABILITY.DATE.eq(date))
            .orderBy(PROVIDER_AVAILABILITY.START_TIME.asc())
            .fetch(RecordMappers::toProviderAvailability);
    }

    public ProviderAvailability save(ProviderAvailability availability) {
        if (findById(availability.getId()).isPresent()) {
            dsl.update(PROVIDER_AVAILABILITY)
                .set(PROVIDER_AVAILABILITY.PROVIDER_ID, availability.getProviderId())
                .set(PROVIDER_AVAILABILITY.DATE, availability.getDate())
                .set(PROVIDER_AVAILABILITY.START_TIME, availability.getStartTime())
                .set(PROVIDER_AVAILABILITY.END_TIME, availability.getEndTime())
                .set(PROVIDER_AVAILABILITY.IS_AVAILABLE, availability.isAvailable())
                .set(PROVIDER_AVAILABILITY.RECURRENCE_RULE, availability.getRecurrenceRule())
                .set(PROVIDER_AVAILABILITY.UPDATED_AT, availability.getUpdatedAt())
                .where(PROVIDER_AVAILABILITY.ID.eq(availability.getId()))
                .execute();
        } else {
            ProviderAvailabilityRecord record = dsl.newRecord(PROVIDER_AVAILABILITY);
            record.setId(availability.getId());
            record.setProviderId(availability.getProviderId());
            record.setDate(availability.getDate());
            record.setStartTime(availability.getStartTime());
            record.setEndTime(availability.getEndTime());
            record.setIsAvailable(availability.isAvailable());
            record.setRecurrenceRule(availability.getRecurrenceRule());
            record.setCreatedAt(availability.getCreatedAt());
            record.setUpdatedAt(availability.getUpdatedAt());
            record.insert();
        }
        return availability;
    }

    public void deleteById(String id) {
        dsl.deleteFrom(PROVIDER_AVAILABILITY).where(PROVIDER_AVAILABILITY.ID.eq(id)).execute();
    }

    public void deleteByProviderIdAndDateRange(String providerId, LocalDate startDate, LocalDate endDate) {
        dsl.deleteFrom(PROVIDER_AVAILABILITY)
            .where(PROVIDER_AVAILABILITY.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_AVAILABILITY.DATE.between(startDate, endDate))
            .execute();
    }
}