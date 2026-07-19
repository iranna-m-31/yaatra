package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyTransaction {
    private String id;
    private String userId;
    private String type;
    private Integer amount;
    private Integer balanceAfter;
    private String description;
    private String referenceId;
    private String referenceType;
    private Instant createdAt;
}