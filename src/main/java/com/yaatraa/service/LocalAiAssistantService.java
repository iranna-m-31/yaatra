package com.yaatraa.service;

import com.yaatraa.model.Place;
import com.yaatraa.repo.PlaceRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class LocalAiAssistantService {

  private final PlaceRepository placeRepository;

  public LocalAiAssistantService(PlaceRepository placeRepository) {
    this.placeRepository = placeRepository;
  }

  public String reply(String region, String message) {
    List<Place> places = placeRepository.findByRegion(region, null);
    if (places.isEmpty()) {
      return "I can help you plan in "
          + region
          + ". Add stops on the map, then tap Generate itineraries for day-by-day plans.";
    }

    String lower = message.toLowerCase(Locale.ROOT);
    if (lower.contains("temple") || lower.contains("heritage")) {
      return suggestByCategory(places, region, "TEMPLE", "heritage");
    }
    if (lower.contains("waterfall") || lower.contains("nature")) {
      return suggestByCategory(places, region, "WATERFALL", "viewpoint");
    }
    if (lower.contains("food") || lower.contains("eat") || lower.contains("restaurant")) {
      return "For "
          + region
          + ", pair your route with local Kodava / regional meals at your stay — add "
          + places.get(0).getName()
          + " and nearby viewpoints, then generate plans for timing suggestions.";
    }
    if (lower.contains("day") || lower.contains("itinerary") || lower.contains("plan")) {
      return "Try a "
          + Math.min(3, Math.max(2, places.size() / 3))
          + "-day loop in "
          + region
          + ": start with "
          + places.get(0).getName()
          + ", add "
          + (places.size() > 1 ? places.get(1).getName() : "a viewpoint")
          + ", tap Return to start (or re-select your first map stop) to close the loop, then Create trip.";
    }

    String highlights =
        places.stream().limit(3).map(Place::getName).reduce((a, b) -> a + ", " + b).orElse(region);
    return "In "
        + region
        + ", popular picks include "
        + highlights
        + ". Draw at least two stops on the map and generate itineraries when ready.";
  }

  private String suggestByCategory(
      List<Place> places, String region, String primaryCategory, String secondaryCategory) {
    List<Place> matches =
        places.stream()
            .filter(
                p ->
                    primaryCategory.equalsIgnoreCase(p.getCategory())
                        || secondaryCategory.equalsIgnoreCase(p.getCategory()))
            .limit(3)
            .toList();
    if (matches.isEmpty()) {
      return "Browse "
          + region
          + " on the map — filter by category and add temples or viewpoints to your route.";
    }
    String names = matches.stream().map(Place::getName).reduce((a, b) -> a + ", " + b).orElse("");
    return "In " + region + ", consider " + names + " on your map route, then generate plans.";
  }
}
