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
public class Referral {
    private String id;
    private String referrerId;
    private String refereeId;
    private String referralCode;
    private String status;
    private BigDecimal rewardCredits;
    private String refereeFirstBookingId;
    private Instant createdAt;
    private Instant completedAt;
}