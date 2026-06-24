package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Waypoint {
  private String id;
  private String tripId;
  private String placeId;
  private Integer sequenceOrder;
  private Double latitude;
  private Double longitude;
}
