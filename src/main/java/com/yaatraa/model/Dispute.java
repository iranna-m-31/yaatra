package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Dispute {
    private String id;
    private String bookingId;
    private String initiatedBy;
    private String initiatedByRole;
    private String reason;
    private String description;
    private String status;
    private String mediatorId;
    private String resolution;
    private String ruling;
    private BigDecimal refundAmount;
    private Instant slaDeadline;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant resolvedAt;
}