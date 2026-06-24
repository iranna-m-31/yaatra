package com.yaatraa.service;

import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.model.Waypoint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class ItineraryRulesEngine {

  private static final BigDecimal FOOD_PER_DAY = new BigDecimal("800");
  private static final BigDecimal STAY_PER_NIGHT = new BigDecimal("2500");
  private static final BigDecimal TRANSPORT_PER_KM = new BigDecimal("12");
  private static final BigDecimal BUFFER = new BigDecimal("1.10");

  private final OsrmClient osrmClient;
  private final ObjectMapper objectMapper;

  public ItineraryRulesEngine(OsrmClient osrmClient, ObjectMapper objectMapper) {
    this.osrmClient = osrmClient;
    this.objectMapper = objectMapper;
  }

  public List<Itinerary> generateVariants(Trip trip, List<Waypoint> waypoints, int groupSize) {
    List<double[]> coords = new ArrayList<>();
    for (Waypoint wp : waypoints) {
      if (wp.getLatitude() != null && wp.getLongitude() != null) {
        coords.add(new double[] {wp.getLatitude(), wp.getLongitude()});
      }
    }
    OsrmClient.RouteResult route = osrmClient.route(coords);
    int days = trip.getDays() != null && trip.getDays() > 0 ? trip.getDays() : 3;
    BigDecimal entryFees = BigDecimal.ZERO;
    BigDecimal transport =
        TRANSPORT_PER_KM.multiply(BigDecimal.valueOf(route.distanceKm())).setScale(2, RoundingMode.HALF_UP);
    BigDecimal stay =
        STAY_PER_NIGHT.multiply(BigDecimal.valueOf(Math.max(days - 1, 1))).setScale(2, RoundingMode.HALF_UP);
    BigDecimal food = FOOD_PER_DAY.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    BigDecimal subtotal = entryFees.add(transport).add(stay).add(food);
    BigDecimal groupTotal = subtotal.multiply(BUFFER).setScale(2, RoundingMode.HALF_UP);
    BigDecimal perPerson =
        groupTotal.divide(BigDecimal.valueOf(Math.max(groupSize, 1)), 2, RoundingMode.HALF_UP);

    List<Itinerary> variants = new ArrayList<>();
    variants.add(buildVariant(trip, "Balanced", route, days, perPerson, groupTotal, subtotal, waypoints));
    variants.add(
        buildVariant(
            trip,
            "Scenic",
            route,
            days,
            perPerson.multiply(new BigDecimal("1.08")).setScale(2, RoundingMode.HALF_UP),
            groupTotal.multiply(new BigDecimal("1.08")).setScale(2, RoundingMode.HALF_UP),
            subtotal,
            waypoints));
    variants.add(
        buildVariant(
            trip,
            "Budget",
            route,
            days,
            perPerson.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP),
            groupTotal.multiply(new BigDecimal("0.85")).setScale(2, RoundingMode.HALF_UP),
            subtotal,
            waypoints));
    return variants;
  }

  private Itinerary buildVariant(
      Trip trip,
      String name,
      OsrmClient.RouteResult route,
      int days,
      BigDecimal perPerson,
      BigDecimal groupTotal,
      BigDecimal subtotal,
      List<Waypoint> waypoints) {
    Map<String, Object> schedule = new LinkedHashMap<>();
    schedule.put("days", days);
    schedule.put("driveHours", route.durationHours());
    schedule.put("distanceKm", route.distanceKm());
    schedule.put("region", trip.getDestinationRegion());
    schedule.put("legs", buildLegs(route, waypoints));

    Map<String, Object> breakdown = new LinkedHashMap<>();
    breakdown.put("transport", subtotal.multiply(new BigDecimal("0.25")));
    breakdown.put("stay", subtotal.multiply(new BigDecimal("0.45")));
    breakdown.put("food", subtotal.multiply(new BigDecimal("0.20")));
    breakdown.put("entry", subtotal.multiply(new BigDecimal("0.10")));
    breakdown.put("bufferPercent", 10);

    try {
      return Itinerary.builder()
          .tripId(trip.getId())
          .variantName(name)
          .summary(name + " route across " + days + " days in " + trip.getDestinationRegion())
          .totalCostPerPerson(perPerson)
          .totalCostGroup(groupTotal)
          .dayScheduleJson(objectMapper.writeValueAsString(schedule))
          .costBreakdownJson(objectMapper.writeValueAsString(breakdown))
          .selected(false)
          .build();
    } catch (Exception e) {
      return Itinerary.builder()
          .tripId(trip.getId())
          .variantName(name)
          .summary(name + " itinerary")
          .totalCostPerPerson(perPerson)
          .totalCostGroup(groupTotal)
          .selected(false)
          .build();
    }
  }

  private List<Map<String, Object>> buildLegs(OsrmClient.RouteResult route, List<Waypoint> waypoints) {
    List<Map<String, Object>> legs = new ArrayList<>();
    var osrmLegs = route.legs();
    for (int i = 0; i < Math.max(1, waypoints.size() - 1); i++) {
      Map<String, Object> leg = new LinkedHashMap<>();
      String from = label(waypoints, i);
      String to = label(waypoints, i + 1);
      leg.put("from", from);
      leg.put("to", to);
      if (i < osrmLegs.size()) {
        var node = osrmLegs.get(i);
        leg.put("driveMinutes", Math.round(node.path("duration").asDouble(0) / 60.0));
        leg.put("distanceKm", Math.round(node.path("distance").asDouble(0) / 100.0) / 10.0);
      } else {
        leg.put("driveMinutes", 30);
        leg.put("distanceKm", 10.0);
      }
      leg.put("haltMinutes", 30);
      leg.put("sceneryMinutes", 20);
      legs.add(leg);
    }
    return legs;
  }

  private String label(List<Waypoint> waypoints, int index) {
    if (index >= 0 && index < waypoints.size()) {
      Waypoint wp = waypoints.get(index);
      if (wp.getPlaceId() != null) return wp.getPlaceId();
    }
    return "Stop " + (index + 1);
  }
}
