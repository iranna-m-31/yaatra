package com.yaatraa.repo;

import static generated.jooq.tables.ProviderAnalytics.PROVIDER_ANALYTICS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.ProviderAnalytics;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class ProviderAnalyticsRepository {

    private final DSLContext dsl;

    public ProviderAnalyticsRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<ProviderAnalytics> findById(String providerId, LocalDate date) {
        return dsl.selectFrom(PROVIDER_ANALYTICS)
            .where(PROVIDER_ANALYTICS.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_ANALYTICS.DATE.eq(date))
            .fetchOptional(RecordMappers::toProviderAnalytics);
    }

    public List<ProviderAnalytics> findByProviderIdAndDateRange(
            String providerId, LocalDate startDate, LocalDate endDate, Pagination pagination) {
        return dsl.selectFrom(PROVIDER_ANALYTICS)
            .where(PROVIDER_ANALYTICS.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_ANALYTICS.DATE.between(startDate, endDate))
            .orderBy(PROVIDER_ANALYTICS.DATE.asc())
            .limit(JooqSupport.limit(pagination))
            .offset(JooqSupport.offset(pagination))
            .fetch(RecordMappers::toProviderAnalytics);
    }

    public List<ProviderAnalytics> findByProviderIdAndDateRange(
            String providerId, LocalDate startDate, LocalDate endDate) {
        return dsl.selectFrom(PROVIDER_ANALYTICS)
            .where(PROVIDER_ANALYTICS.PROVIDER_ID.eq(providerId))
            .and(PROVIDER_ANALYTICS.DATE.between(startDate, endDate))
            .orderBy(PROVIDER_ANALYTICS.DATE.asc())
            .fetch(RecordMappers::toProviderAnalytics);
    }

    public ProviderAnalytics save(ProviderAnalytics analytics) {
        // Not used directly - provider analytics are computed from booking requests
        return analytics;
    }
}