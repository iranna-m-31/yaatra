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
public class AdminFeatureFlag {
    private String id;
    private String flagKey;
    private String description;
    private Boolean enabled;
    private Integer rolloutPercentage;
    private String targetRoles;
    private String targetRegions;
    private Instant createdAt;
    private Instant updatedAt;
}