package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CohortRetention {
    private LocalDate cohortMonth;
    private Integer periodNumber;
    private String region;
    private Integer totalUsers;
    private Integer activeUsers;
    private Instant createdAt;
}