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
public class FunnelMetricsDaily {
    private LocalDate date;
    private String stage;
    private String region;
    private Integer count;
    private Instant createdAt;
}