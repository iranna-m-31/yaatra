package com.yaatraa.repo;

import static generated.jooq.tables.CohortRetention.COHORT_RETENTION;
import static generated.jooq.tables.FunnelMetricsDaily.FUNNEL_METRICS_DAILY;
import static generated.jooq.tables.LtvMetrics.LTV_METRICS;

import com.yaatraa.model.CohortRetention;
import com.yaatraa.model.FunnelMetricsDaily;
import com.yaatraa.model.LtvMetrics;
import generated.jooq.tables.records.CohortRetentionRecord;
import generated.jooq.tables.records.FunnelMetricsDailyRecord;
import generated.jooq.tables.records.LtvMetricsRecord;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class AdminAnalyticsRepository {

    private final DSLContext dsl;

    public AdminAnalyticsRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    // Funnel Metrics Daily
    public List<FunnelMetricsDaily> findFunnelMetrics(LocalDate startDate, LocalDate endDate, String region) {
        var query = dsl.selectFrom(FUNNEL_METRICS_DAILY)
            .where(FUNNEL_METRICS_DAILY.DATE.ge(startDate))
            .and(FUNNEL_METRICS_DAILY.DATE.le(endDate));
        if (region != null) {
            query = query.and(FUNNEL_METRICS_DAILY.REGION.eq(region));
        }
        return query.orderBy(FUNNEL_METRICS_DAILY.DATE, FUNNEL_METRICS_DAILY.STAGE)
            .fetch(RecordMappers::toFunnelMetricsDaily);
    }

    public List<FunnelMetricsDaily> findFunnelMetricsByStage(String stage) {
        return dsl.selectFrom(FUNNEL_METRICS_DAILY)
            .where(FUNNEL_METRICS_DAILY.STAGE.eq(stage))
            .orderBy(FUNNEL_METRICS_DAILY.DATE.desc())
            .fetch(RecordMappers::toFunnelMetricsDaily);
    }

    public FunnelMetricsDaily upsertFunnelMetrics(FunnelMetricsDaily metrics) {
        FunnelMetricsDailyRecord record = dsl.newRecord(FUNNEL_METRICS_DAILY);
        record.setDate(metrics.getDate());
        record.setStage(metrics.getStage());
        record.setRegion(metrics.getRegion());
        record.setCount(metrics.getCount());
        record.setCreatedAt(metrics.getCreatedAt() != null ? OffsetDateTime.ofInstant(metrics.getCreatedAt(), ZoneOffset.UTC) : OffsetDateTime.now());
        record.insert();
        return findFunnelMetricsByKey(metrics.getDate(), metrics.getStage(), metrics.getRegion()).orElseThrow();
    }

    private Optional<FunnelMetricsDaily> findFunnelMetricsByKey(LocalDate date, String stage, String region) {
        return dsl.selectFrom(FUNNEL_METRICS_DAILY)
            .where(FUNNEL_METRICS_DAILY.DATE.eq(date))
            .and(FUNNEL_METRICS_DAILY.STAGE.eq(stage))
            .and(FUNNEL_METRICS_DAILY.REGION.eq(region))
            .fetchOptional(RecordMappers::toFunnelMetricsDaily);
    }

    // Cohort Retention
    public List<CohortRetention> findCohortRetention(LocalDate cohortMonth, String region) {
        var condition = COHORT_RETENTION.COHORT_MONTH.isNotNull(); // always true condition
        if (cohortMonth != null) {
            condition = condition.and(COHORT_RETENTION.COHORT_MONTH.eq(cohortMonth));
        }
        if (region != null) {
            condition = condition.and(COHORT_RETENTION.REGION.eq(region));
        }
        return dsl.selectFrom(COHORT_RETENTION)
            .where(condition)
            .orderBy(COHORT_RETENTION.PERIOD_NUMBER)
            .fetch(RecordMappers::toCohortRetention);
    }

    public List<CohortRetention> findCohortRetention() {
        return findAllCohortRetention();
    }

    public List<CohortRetention> findAllCohortRetention() {
        return dsl.selectFrom(COHORT_RETENTION)
            .orderBy(COHORT_RETENTION.COHORT_MONTH.desc(), COHORT_RETENTION.PERIOD_NUMBER)
            .fetch(RecordMappers::toCohortRetention);
    }

    public CohortRetention upsertCohortRetention(CohortRetention cohort) {
        CohortRetentionRecord record = dsl.newRecord(COHORT_RETENTION);
        record.setCohortMonth(cohort.getCohortMonth());
        record.setPeriodNumber(cohort.getPeriodNumber());
        record.setRegion(cohort.getRegion());
        record.setTotalUsers(cohort.getTotalUsers());
        record.setActiveUsers(cohort.getActiveUsers());
        record.setCreatedAt(cohort.getCreatedAt() != null ? OffsetDateTime.ofInstant(cohort.getCreatedAt(), ZoneOffset.UTC) : OffsetDateTime.now());
        record.insert();
        return findCohortRetentionByKey(cohort.getCohortMonth(), cohort.getPeriodNumber(), cohort.getRegion()).orElseThrow();
    }

    private Optional<CohortRetention> findCohortRetentionByKey(LocalDate cohortMonth, Integer periodNumber, String region) {
        return dsl.selectFrom(COHORT_RETENTION)
            .where(COHORT_RETENTION.COHORT_MONTH.eq(cohortMonth))
            .and(COHORT_RETENTION.PERIOD_NUMBER.eq(periodNumber))
            .and(COHORT_RETENTION.REGION.eq(region))
            .fetchOptional(RecordMappers::toCohortRetention);
    }

    // LTV Metrics
    public Optional<LtvMetrics> findLtvMetricsByProviderId(String providerId) {
        return dsl.selectFrom(LTV_METRICS)
            .where(LTV_METRICS.PROVIDER_ID.eq(providerId))
            .fetchOptional(RecordMappers::toLtvMetrics);
    }

    public List<LtvMetrics> findAllLtvMetrics() {
        return dsl.selectFrom(LTV_METRICS)
            .orderBy(LTV_METRICS.TOTAL_REVENUE.desc())
            .fetch(RecordMappers::toLtvMetrics);
    }

    public LtvMetrics upsertLtvMetrics(LtvMetrics metrics) {
        LtvMetricsRecord record = dsl.newRecord(LTV_METRICS);
        record.setProviderId(metrics.getProviderId());
        record.setTotalBookings(metrics.getTotalBookings());
        record.setCompletedBookings(metrics.getCompletedBookings());
        record.setTotalRevenue(metrics.getTotalRevenue());
        record.setAvgBookingValue(metrics.getAvgBookingValue());
        record.setAvgRating(metrics.getAvgRating());
        record.setLifetimeDays(metrics.getLifetimeDays());
        record.setLastBookingDate(metrics.getLastBookingDate());
        record.setUpdatedAt(metrics.getUpdatedAt() != null ? OffsetDateTime.ofInstant(metrics.getUpdatedAt(), ZoneOffset.UTC) : OffsetDateTime.now());
        record.insert();
        return findLtvMetricsByProviderId(metrics.getProviderId()).orElseThrow();
    }
}