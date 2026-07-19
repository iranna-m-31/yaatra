package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderAnalytics {
    private String providerId;
    private String businessName;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer totalRequests;
    private Integer acceptedRequests;
    private Integer cancelledRequests;
    private BigDecimal totalRevenue;
    private Double acceptanceRate;
    private Integer avgResponseTimeMinutes;
    private Double avgRating;
    private List<DailyMetric> dailyMetrics;
    private List<CategoryRevenue> revenueByCategory;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyMetric {
        private LocalDate date;
        private Integer requestsReceived;
        private Integer requestsAccepted;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryRevenue {
        private String category;
        private BigDecimal revenue;
        private Integer bookings;
    }
}