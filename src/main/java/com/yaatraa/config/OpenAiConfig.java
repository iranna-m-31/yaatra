package com.yaatraa.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.Generation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Configuration
@ConditionalOnProperty(prefix = "yaatraa.ai", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OpenAiConfig {

  @Bean
  @ConditionalOnMissingBean
  public ChatModel openAiChatModel(
      @Value("${spring.ai.openai.api-key}") String apiKey,
      @Value("${spring.ai.openai.base-url:https://openrouter.ai/api/v1}") String baseUrl,
      @Value("${spring.ai.openai.chat.options.model:nvidia/nemotron-3-ultra-550b-a55b:free}") String model,
      @Value("${spring.ai.openai.chat.options.temperature:0.5}") double temperature) {

    if (apiKey == null || apiKey.isBlank()) {
      return new NoOpChatModel();
    }

    WebClient webClient = WebClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("Authorization", "Bearer " + apiKey)
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader("HTTP-Referer", "https://yaatraa.com")
        .defaultHeader("X-Title", "Yaatraa Travel Platform")
        .build();

    return new OpenRouterChatModel(webClient, model, temperature);
  }

  @Bean
  public ChatClient chatClient(ChatModel chatModel) {
    return ChatClient.builder(chatModel).build();
  }

  // Custom ChatModel that wraps OpenRouter API
  private static class OpenRouterChatModel implements ChatModel {

    private final WebClient webClient;
    private final String model;
    private final double temperature;

    OpenRouterChatModel(WebClient webClient, String model, double temperature) {
      this.webClient = webClient;
      this.model = model;
      this.temperature = temperature;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
      Map<String, Object> body = buildRequestBody(prompt);

      Map<String, Object> response = webClient.post()
          .uri("/chat/completions")
          .bodyValue(body)
          .retrieve()
          .bodyToMono(Map.class)
          .block();

      if (response == null) {
        return new ChatResponse(List.of(
            new Generation(new AssistantMessage("AI service returned empty response."))
        ));
      }

      @SuppressWarnings("unchecked")
      List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
      if (choices == null || choices.isEmpty()) {
        return new ChatResponse(List.of(
            new Generation(new AssistantMessage("AI service returned no choices."))
        ));
      }

      @SuppressWarnings("unchecked")
      Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
      String content = (String) message.get("content");

      return new ChatResponse(List.of(
          new Generation(new AssistantMessage(content != null ? content : ""))
      ));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
      return Flux.just(call(prompt));
    }

    private Map<String, Object> buildRequestBody(Prompt prompt) {
      return Map.of(
          "model", model,
          "temperature", temperature,
          "max_tokens", 2000,
          "messages", prompt.getInstructions().stream()
              .map(instr -> Map.of("role", instr.getMessageType().name().toLowerCase(), "content", instr.getText()))
              .toList()
      );
    }
  }

  // No-op chat model for when AI is disabled or not configured
  private static class NoOpChatModel implements ChatModel {
    @Override
    public ChatResponse call(Prompt prompt) {
      return new ChatResponse(
          List.of(
              new Generation(
                  new AssistantMessage(
                      "AI service not configured. Please set OPENROUTER_API_KEY."
              )
          )
      ));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
      return Flux.just(call(prompt));
    }
  }
}
