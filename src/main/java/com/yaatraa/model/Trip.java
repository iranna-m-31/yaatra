package com.yaatraa.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trip {
  private String id;
  private String userId;
  private String title;
  private String status;
  private String startPoint;
  private String destinationRegion;
  private Integer days;
  private String budgetTier;
  private String travelStyle;
  private Integer groupSize;
  private String selectedPlanId;
  private Instant createdAt;
  private java.util.List<TripWaypointInput> waypoints;
}
