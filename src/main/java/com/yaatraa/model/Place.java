package com.yaatraa.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Place {
  private String id;
  private String name;
  private String category;
  private String region;
  private Double latitude;
  private Double longitude;
  private BigDecimal entryFee;
  private Integer popularityScore;
  private String description;
  private Boolean ticketRequired;
  private String ticketAuthority;
  private String ticketBookingUrl;
  private String ticketAvailability;
}
