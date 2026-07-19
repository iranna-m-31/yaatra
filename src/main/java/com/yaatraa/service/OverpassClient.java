package com.yaatraa.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
public class OverpassClient {

  private final RestClient restClient;

  public OverpassClient(@Qualifier("overpassRestClient") RestClient restClient) {
    this.restClient = restClient;
  }

  public JsonNode queryPois(double lat, double lon, double radiusMeters, String category) {
    String amenityFilter =
        switch (category != null ? category.toLowerCase() : "") {
          case "food" -> "amenity=restaurant";
          case "stay" -> "tourism=hotel";
          case "viewpoint" -> "tourism=viewpoint";
          default -> "tourism=attraction";
        };
    String query =
        """
        [out:json][timeout:25];
        (
          node[%s](around:%f,%f,%f);
        );
        out body 20;
        """
            .formatted(amenityFilter, radiusMeters, lat, lon);

    try {
      return executeQuery(query);
    } catch (Exception e) {
      return null;
    }
  }

  private JsonNode executeQuery(String query) {
    return restClient.post().body(query).retrieve().body(JsonNode.class);
  }
}