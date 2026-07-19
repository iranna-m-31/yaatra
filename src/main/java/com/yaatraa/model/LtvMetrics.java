package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LtvMetrics {
    private String providerId;
    private Integer totalBookings;
    private Integer completedBookings;
    private BigDecimal totalRevenue;
    private BigDecimal avgBookingValue;
    private BigDecimal avgRating;
    private Integer lifetimeDays;
    private LocalDate lastBookingDate;
    private Instant updatedAt;
}