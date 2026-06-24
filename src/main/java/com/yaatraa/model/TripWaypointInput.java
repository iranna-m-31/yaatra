package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripWaypointInput {
  private Double latitude;
  private Double longitude;
  private String placeId;
  private String placeName;
}
