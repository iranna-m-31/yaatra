package com.yaatraa.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Region {
  String id;
  String name;
  String state;
  double centroidLat;
  double centroidLng;
  double defaultRadiusKm;
  String status;
}
