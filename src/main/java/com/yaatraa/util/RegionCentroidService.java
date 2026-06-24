package com.yaatraa.util;

import com.yaatraa.model.Region;
import com.yaatraa.repo.RegionRepository;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RegionCentroidService {

  private static final Map<String, double[]> FALLBACK =
      Map.ofEntries(
          Map.entry("Coorg", new double[] {12.4200, 75.7400}),
          Map.entry("Hampi", new double[] {15.3300, 76.4650}),
          Map.entry("Mysuru", new double[] {12.2958, 76.6394}),
          Map.entry("Gokarna", new double[] {14.5470, 74.3188}),
          Map.entry("Ooty", new double[] {11.5050, 76.6900}),
          Map.entry("Kodaikanal", new double[] {10.2381, 77.4892}),
          Map.entry("Pondicherry", new double[] {11.9416, 79.8083}),
          Map.entry("Munnar", new double[] {10.0889, 77.0595}),
          Map.entry("Wayanad", new double[] {11.6854, 76.1320}),
          Map.entry("Alleppey", new double[] {9.4981, 76.3388}));

  private final RegionRepository regionRepository;

  public RegionCentroidService(RegionRepository regionRepository) {
    this.regionRepository = regionRepository;
  }

  public double[] forRegion(String region) {
    Optional<Region> db = regionRepository.findByName(region);
    if (db.isPresent()) {
      return new double[] {db.get().getCentroidLat(), db.get().getCentroidLng()};
    }
    return FALLBACK.getOrDefault(region, FALLBACK.get("Coorg"));
  }
}
