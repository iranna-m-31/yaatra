package com.yaatraa.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class GeminiEnvironmentPostProcessor implements EnvironmentPostProcessor {

  @Override
  public void postProcessEnvironment(
      ConfigurableEnvironment environment, SpringApplication application) {
    String token = environment.getProperty("GEMINI_API_TOKEN");
    if (token == null || token.isBlank()) {
      return;
    }
    environment.addActiveProfile("ai");
    Map<String, Object> props = new HashMap<>();
    props.put("spring.ai.model.chat", "google-genai");
    props.put("spring.ai.google.genai.api-key", token);
    environment
        .getPropertySources()
        .addFirst(new MapPropertySource("geminiTokenOverrides", props));
  }
}
