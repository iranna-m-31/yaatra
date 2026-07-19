package com.yaatraa.model;

import java.math.BigDecimal;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProvider {
  private String id;
  private String userId;
  private String businessName;
  private String region;
  private Double latitude;
  private Double longitude;
  private Double serviceRadiusKm;
  private String kycStatus;
  private BigDecimal basePrice;
  private Integer capacity;
  private boolean active;
  private Set<String> categories;
  private int onboardingStep;
}
