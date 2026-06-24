package com.yaatraa.util;

import java.util.Map;

public final class RegionCentroids {

  private static final Map<String, double[]> CENTROIDS =
      Map.of(
          "Coorg", new double[] {12.4200, 75.7400},
          "Ooty", new double[] {11.5050, 76.6900},
          "Hampi", new double[] {15.3300, 76.4650});

  private RegionCentroids() {}

  public static double[] forRegion(String region) {
    return CENTROIDS.getOrDefault(region, CENTROIDS.get("Coorg"));
  }
}
