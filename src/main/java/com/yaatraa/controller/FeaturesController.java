package com.yaatraa.controller;

import java.util.Map;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
public class FeaturesController {

  private final ObjectProvider<com.yaatraa.service.ItineraryAiService> itineraryAiService;
  private final ObjectProvider<ChatModel> chatModel;

  public FeaturesController(
      ObjectProvider<com.yaatraa.service.ItineraryAiService> itineraryAiService,
      ObjectProvider<ChatModel> chatModel) {
    this.itineraryAiService = itineraryAiService;
    this.chatModel = chatModel;
  }

  @GetMapping("/features")
  public Map<String, Object> features() {
    boolean gemini =
        itineraryAiService.getIfAvailable() != null || chatModel.getIfAvailable() != null;
    return Map.of(
        "aiEnrichment", gemini,
        "aiChat", gemini);
  }
}
