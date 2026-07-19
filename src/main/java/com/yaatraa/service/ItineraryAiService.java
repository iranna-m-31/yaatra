package com.yaatraa.service;

import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.model.Waypoint;
import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@ConditionalOnProperty(
    prefix = "yaatraa.ai",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class ItineraryAiService {

  private final ChatClient chatClient;
  private final ObjectMapper objectMapper;

  public ItineraryAiService(
      ChatModel chatModel,
      ObjectMapper objectMapper,
      @Value("${yaatraa.ai.enabled:true}") boolean enabled) {
    this.objectMapper = objectMapper;
    this.chatClient = enabled ? ChatClient.builder(chatModel).build() : null;
  }

  public List<Itinerary> enrichVariants(Trip trip, List<Waypoint> waypoints, List<Itinerary> baseVariants) {
    if (chatClient == null || baseVariants.isEmpty()) {
      return baseVariants;
    }
    try {
      List<String> stopDescriptions = new ArrayList<>();
      for (Waypoint wp : waypoints) {
        if (wp.getLatitude() != null && wp.getLongitude() != null) {
          stopDescriptions.add(
              String.format(
                  "(%.4f, %.4f)%s",
                  wp.getLatitude(),
                  wp.getLongitude(),
                  wp.getPlaceId() != null ? " placeId=" + wp.getPlaceId() : ""));
        }
      }
      String routeContext = "";
      if (!baseVariants.isEmpty() && baseVariants.get(0).getDayScheduleJson() != null) {
        try {
          JsonNode schedule = objectMapper.readTree(baseVariants.get(0).getDayScheduleJson());
          routeContext =
              String.format(
                  "Route distance ~%.1f km, drive ~%.1f hours.",
                  schedule.path("distanceKm").asDouble(0),
                  schedule.path("driveHours").asDouble(0));
        } catch (Exception ignored) {
          /* use empty route context */
        }
      }
      for (Itinerary variant : baseVariants) {
        String prompt =
            """
            Write a concise 2-sentence itinerary summary for variant "%s".
            Trip: %d days in %s, %d travellers, budget tier %s, travel style %s.
            Stops: %s
            %s
            Cost per person: %s INR (do not change costs).
            Return only the summary text.
            """
                .formatted(
                    variant.getVariantName(),
                    trip.getDays() != null ? trip.getDays() : 3,
                    trip.getDestinationRegion(),
                    trip.getGroupSize() != null ? trip.getGroupSize() : 1,
                    trip.getBudgetTier() != null ? trip.getBudgetTier() : "standard",
                    trip.getTravelStyle() != null ? trip.getTravelStyle() : "mixed",
                    stopDescriptions.isEmpty() ? "region default route" : String.join(" -> ", stopDescriptions),
                    routeContext,
                    variant.getTotalCostPerPerson());
        String response = chatClient.prompt().user(prompt).call().content();
        if (response != null && !response.isBlank()) {
          variant.setSummary(response.trim());
        }
      }
    } catch (Exception ignored) {
      // Fall back to rules-only variants when AI is unavailable.
    }
    return baseVariants;
  }
}
