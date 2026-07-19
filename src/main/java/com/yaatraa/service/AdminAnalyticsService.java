package com.yaatraa.service;

import com.yaatraa.model.CohortRetention;
import com.yaatraa.model.FunnelMetricsDaily;
import com.yaatraa.model.LtvMetrics;
import com.yaatraa.repo.AdminAnalyticsRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private final AdminAnalyticsRepository repository;

    public List<FunnelMetricsDaily> getFunnelMetrics(LocalDate startDate, LocalDate endDate, String region) {
        return repository.findFunnelMetrics(startDate, endDate, region);
    }

    public List<CohortRetention> getCohortRetention(LocalDate cohortMonth, String region) {
        return repository.findCohortRetention(cohortMonth, region);
    }

    public List<LtvMetrics> getLtvMetrics() {
        return repository.findAllLtvMetrics();
    }

    public Optional<LtvMetrics> getLtvMetricsByProvider(String providerId) {
        return repository.findLtvMetricsByProviderId(providerId);
    }
}