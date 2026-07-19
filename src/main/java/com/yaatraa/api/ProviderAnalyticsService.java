package com.yaatraa.api;

import com.yaatraa.model.ProviderAnalytics;
import java.time.LocalDate;
import java.util.List;

public interface ProviderAnalyticsService {
    ProviderAnalytics getAnalytics(String providerId, LocalDate startDate, LocalDate endDate);
    List<ProviderAnalytics> getAllProvidersAnalytics(LocalDate startDate, LocalDate endDate);
}