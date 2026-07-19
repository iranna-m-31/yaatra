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
public class LoyaltyWallet {
    private String userId;
    private Integer creditsBalance;
    private String tier;
    private Integer lifetimeCreditsEarned;
    private Integer lifetimeCreditsSpent;
    private Integer totalBookings;
    private Instant createdAt;
    private Instant updatedAt;
}