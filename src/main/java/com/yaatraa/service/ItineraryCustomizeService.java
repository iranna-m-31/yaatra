package com.yaatraa.service;

import com.yaatraa.model.Itinerary;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.PlatformConfigRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Service
public class ItineraryCustomizeService {

  private final ItineraryRepository itineraryRepository;
  private final PlatformConfigRepository platformConfigRepository;
  private final ObjectMapper objectMapper;

  public ItineraryCustomizeService(
      ItineraryRepository itineraryRepository,
      PlatformConfigRepository platformConfigRepository,
      ObjectMapper objectMapper) {
    this.itineraryRepository = itineraryRepository;
    this.platformConfigRepository = platformConfigRepository;
    this.objectMapper = objectMapper;
  }

  @SuppressWarnings("unchecked")
  public Itinerary customize(String itineraryId, Map<String, Object> body) {
    Itinerary itinerary =
        itineraryRepository
            .findById(itineraryId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Itinerary not found"));
    int minHalt = configInt("min_halt_minutes", 15);
    int minScenery = configInt("min_scenery_minutes", 10);
    int minCostPercent = configInt("min_segment_cost_percent", 70);

    try {
      ObjectNode schedule = (ObjectNode) objectMapper.readTree(itinerary.getDayScheduleJson());
      ArrayNode legs = schedule.withArray("legs");
      Object legUpdates = body.get("legs");
      if (legUpdates instanceof List<?> updates) {
        for (Object item : updates) {
          if (!(item instanceof Map<?, ?> legMap)) continue;
          int index = ((Number) legMap.get("index")).intValue();
          if (index < 0 || index >= legs.size()) continue;
          ObjectNode leg = (ObjectNode) legs.get(index);
          int halt =
              legMap.containsKey("haltMinutes")
                  ? ((Number) legMap.get("haltMinutes")).intValue()
                  : leg.path("haltMinutes").asInt(30);
          int scenery =
              legMap.containsKey("sceneryMinutes")
                  ? ((Number) legMap.get("sceneryMinutes")).intValue()
                  : leg.path("sceneryMinutes").asInt(20);
          if (halt < minHalt) {
            throw new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY, "Halt minutes below minimum " + minHalt);
          }
          if (scenery < minScenery) {
            throw new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY, "Scenery minutes below minimum " + minScenery);
          }
          leg.put("haltMinutes", halt);
          leg.put("sceneryMinutes", scenery);
        }
      }
      BigDecimal base = itinerary.getTotalCostPerPerson();
      BigDecimal floor =
          base
              .multiply(BigDecimal.valueOf(minCostPercent))
              .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
      BigDecimal adjusted = base;
      for (JsonNode leg : legs) {
        int extraHalt = Math.max(0, leg.path("haltMinutes").asInt(30) - 30);
        int extraScenery = Math.max(0, leg.path("sceneryMinutes").asInt(20) - 20);
        adjusted =
            adjusted.add(BigDecimal.valueOf((extraHalt + extraScenery) * 2L)).setScale(2, RoundingMode.HALF_UP);
      }
      if (adjusted.compareTo(floor) < 0) {
        adjusted = floor;
      }
      itinerary.setDayScheduleJson(objectMapper.writeValueAsString(schedule));
      itinerary.setTotalCostPerPerson(adjusted);
      itinerary.setTotalCostGroup(adjusted);
      return itineraryRepository.save(itinerary);
    } catch (ResponseStatusException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid customize payload");
    }
  }

  private int configInt(String key, int defaultValue) {
    return platformConfigRepository
        .getConfigValue(key)
        .map(v -> {
          try {
            return Integer.parseInt(v);
          } catch (NumberFormatException e) {
            return defaultValue;
          }
        })
        .orElse(defaultValue);
  }
}
