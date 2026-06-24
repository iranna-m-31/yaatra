package com.yaatraa.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
public class OsrmClient {

  private final RestClient restClient;

  public OsrmClient(@Qualifier("osrmRestClient") RestClient restClient) {
    this.restClient = restClient;
  }

  public RouteResult route(List<double[]> coordinates) {
    if (coordinates == null || coordinates.size() < 2) {
      return new RouteResult(0, 0, List.of());
    }
    StringBuilder path = new StringBuilder();
    for (double[] coord : coordinates) {
      if (!path.isEmpty()) {
        path.append(';');
      }
      path.append(coord[1]).append(',').append(coord[0]);
    }
    try {
      JsonNode response =
          restClient
              .get()
              .uri("/route/v1/driving/{coords}?overview=false", path.toString())
              .retrieve()
              .body(JsonNode.class);
      if (response == null || !response.has("routes") || response.get("routes").isEmpty()) {
        return new RouteResult(0, 0, List.of());
      }
      JsonNode route = response.get("routes").get(0);
      double distanceMeters = route.path("distance").asDouble(0);
      double durationSeconds = route.path("duration").asDouble(0);
      List<JsonNode> legs = new java.util.ArrayList<>();
      if (route.has("legs")) {
        route.get("legs").forEach(legs::add);
      }
      return new RouteResult(distanceMeters / 1000.0, durationSeconds / 3600.0, legs);
    } catch (Exception e) {
      return new RouteResult(0, 0, List.of());
    }
  }

  public record RouteResult(double distanceKm, double durationHours, List<JsonNode> legs) {}
}
