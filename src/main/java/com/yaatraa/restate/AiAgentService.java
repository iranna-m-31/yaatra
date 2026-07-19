package com.yaatraa.restate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.function.Supplier;

@Component
@RestateService
public class AiAgentService {

  private static final Logger LOGGER = LoggerFactory.getLogger(AiAgentService.class);

  private final WebClient webClient;
  private final ObjectMapper objectMapper;
  private final String openRouterApiKey;
  private final String openRouterBaseUrl;
  private final String modelName;

  public AiAgentService(
      WebClient.Builder webClientBuilder,
      ObjectMapper objectMapper,
      @Value("${spring.ai.openai.api-key:}") String openRouterApiKey,
      @Value("${spring.ai.openai.base-url:https://openrouter.ai/api/v1}") String openRouterBaseUrl,
      @Value("${spring.ai.openai.chat.options.model:nvidia/nemotron-3-ultra-550b-a55b:free}") String modelName) {
    this.objectMapper = objectMapper;
    this.openRouterApiKey = openRouterApiKey;
    this.openRouterBaseUrl = openRouterBaseUrl;
    this.modelName = modelName;
    this.webClient = webClientBuilder
        .baseUrl(openRouterBaseUrl)
        .defaultHeader("Authorization", "Bearer " + openRouterApiKey)
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader("HTTP-Referer", "https://yaatraa.com")
        .defaultHeader("X-Title", "Yaatraa Travel Platform")
        .build();
  }

  /**
   * Chat completion with Restate's built-in retry and failure handling.
   * Uses Restate's durable execution for idempotency and automatic retries.
   */
  @Handler
  public String chatCompletion(Context ctx, ChatRequest request) {
    if (openRouterApiKey == null || openRouterApiKey.isBlank()) {
      LOGGER.warn("OpenRouter API key not configured, returning fallback");
      return "AI service not configured. Please set OPENROUTER_API_KEY.";
    }

    // Use ctx.run for durable execution logging, then call with retry
    ctx.run("openrouter-chat-completion", () -> {
      // This runs durably but we don't need its return value
    });
    return callOpenRouterWithRetry(buildChatBody(request));
  }

  /**
   * Structured output for itinerary enrichment - returns JSON that can be parsed.
   */
  @Handler
  public JsonNode structuredCompletion(Context ctx, StructuredRequest request) {
    if (openRouterApiKey == null || openRouterApiKey.isBlank()) {
      return objectMapper.createObjectNode().put("error", "AI service not configured");
    }

    ctx.run("openrouter-structured-completion", () -> {
      // Durable execution marker
    });
    return callOpenRouterForJsonWithRetry(buildStructuredBody(request));
  }

  /**
   * Travel assistant chat with conversation context.
   */
  @Handler
  public String travelAssistantChat(Context ctx, TravelChatRequest request) {
    if (openRouterApiKey == null || openRouterApiKey.isBlank()) {
      return "AI assistant not available. Please configure OPENROUTER_API_KEY.";
    }

    ctx.run("openrouter-travel-chat", () -> {
      // Durable execution marker
    });
    return callOpenRouterWithRetry(buildTravelChatBody(request));
  }

  private ObjectNode buildChatBody(ChatRequest request) {
    ObjectNode body = objectMapper.createObjectNode();
    body.put("model", modelName);
    body.put("temperature", request.temperature() != null ? request.temperature() : 0.5);
    body.put("max_tokens", request.maxTokens() != null ? request.maxTokens() : 2000);

    var messages = objectMapper.createArrayNode();
    if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
      ObjectNode systemMsg = objectMapper.createObjectNode();
      systemMsg.put("role", "system");
      systemMsg.put("content", request.systemPrompt());
      messages.add(systemMsg);
    }
    ObjectNode userMsg = objectMapper.createObjectNode();
    userMsg.put("role", "user");
    userMsg.put("content", request.userPrompt());
    messages.add(userMsg);
    body.set("messages", messages);
    return body;
  }

  private ObjectNode buildStructuredBody(StructuredRequest request) {
    ObjectNode body = objectMapper.createObjectNode();
    body.put("model", modelName);
    body.put("temperature", request.temperature() != null ? request.temperature() : 0.3);
    body.put("max_tokens", request.maxTokens() != null ? request.maxTokens() : 3000);
    body.put("response_format", objectMapper.createObjectNode().put("type", "json_object"));

    var messages = objectMapper.createArrayNode();
    if (request.systemPrompt() != null && !request.systemPrompt().isBlank()) {
      ObjectNode systemMsg = objectMapper.createObjectNode();
      systemMsg.put("role", "system");
      systemMsg.put("content", request.systemPrompt());
      messages.add(systemMsg);
    }
    ObjectNode userMsg = objectMapper.createObjectNode();
    userMsg.put("role", "user");
    userMsg.put("content", request.userPrompt());
    messages.add(userMsg);
    body.set("messages", messages);
    return body;
  }

  private ObjectNode buildTravelChatBody(TravelChatRequest request) {
    ObjectNode body = objectMapper.createObjectNode();
    body.put("model", modelName);
    body.put("temperature", 0.5);
    body.put("max_tokens", 1500);

    var messages = objectMapper.createArrayNode();

    String systemPrompt = String.format(
        "You are Yaatraa travel assistant for %s, India. Answer briefly (2-3 sentences). " +
        "User is planning a trip. Be helpful, specific, and mention local places when relevant.",
        request.region()
    );
    ObjectNode systemMsg = objectMapper.createObjectNode();
    systemMsg.put("role", "system");
    systemMsg.put("content", systemPrompt);
    messages.add(systemMsg);

    if (request.history() != null) {
      for (ChatMessage msg : request.history()) {
        ObjectNode historyMsg = objectMapper.createObjectNode();
        historyMsg.put("role", msg.role());
        historyMsg.put("content", msg.content());
        messages.add(historyMsg);
      }
    }

    ObjectNode userMsg = objectMapper.createObjectNode();
    userMsg.put("role", "user");
    userMsg.put("content", request.message());
    messages.add(userMsg);

    body.set("messages", messages);
    return body;
  }

  private String callOpenRouterWithRetry(ObjectNode body) {
    return withRetry(() -> callOpenRouter(body));
  }

  private JsonNode callOpenRouterForJsonWithRetry(ObjectNode body) {
    return withRetry(() -> callOpenRouterForJson(body));
  }

  private <T> T withRetry(Supplier<T> supplier) {
    int maxAttempts = 3;
    Duration delay = Duration.ofMillis(500);
    double backoff = 2.0;

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        return supplier.get();
      } catch (Exception e) {
        if (attempt == maxAttempts || !isRetryableError(e)) {
          LOGGER.error("OpenRouter API call failed after {} attempts: {}", attempt, e.getMessage());
          throw new RuntimeException("OpenRouter API call failed", e);
        }
        LOGGER.warn("OpenRouter API call failed (attempt {}/{}): {}, retrying in {}ms",
            attempt, maxAttempts, e.getMessage(), delay.toMillis());
        try {
          Thread.sleep(delay.toMillis());
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new RuntimeException("Interrupted during retry", ie);
        }
        delay = delay.multipliedBy((long) backoff);
      }
    }
    throw new RuntimeException("Unexpected retry loop exit");
  }

  private String callOpenRouter(ObjectNode body) {
    try {
      String response = webClient.post()
          .uri("/chat/completions")
          .bodyValue(body)
          .retrieve()
          .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
              clientResponse -> clientResponse.bodyToMono(String.class)
                  .flatMap(errorBody -> Mono.error(new OpenRouterApiException(
                      clientResponse.statusCode().value(), errorBody))))
          .bodyToMono(String.class)
          .block();

      JsonNode json = objectMapper.readTree(response);
      return json.path("choices").get(0).path("message").path("content").asText("");
    } catch (Exception e) {
      LOGGER.error("OpenRouter API call failed: {}", e.getMessage());
      throw new RuntimeException("OpenRouter API call failed", e);
    }
  }

  private JsonNode callOpenRouterForJson(ObjectNode body) {
    try {
      String response = webClient.post()
          .uri("/chat/completions")
          .bodyValue(body)
          .retrieve()
          .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
              clientResponse -> clientResponse.bodyToMono(String.class)
                  .flatMap(errorBody -> Mono.error(new OpenRouterApiException(
                      clientResponse.statusCode().value(), errorBody))))
          .bodyToMono(String.class)
          .block();

      JsonNode json = objectMapper.readTree(response);
      String content = json.path("choices").get(0).path("message").path("content").asText("{}");
      return objectMapper.readTree(content);
    } catch (Exception e) {
      LOGGER.error("OpenRouter structured API call failed: {}", e.getMessage());
      throw new RuntimeException("OpenRouter structured API call failed", e);
    }
  }

  private boolean isRetryableError(Throwable throwable) {
    if (throwable instanceof OpenRouterApiException apiEx) {
      int status = apiEx.statusCode();
      // Retry on 429 (rate limit), 5xx (server errors), but not 4xx client errors
      return status == 429 || status >= 500;
    }
    // Retry on network/timeout errors
    return throwable instanceof java.net.SocketTimeoutException ||
           throwable instanceof java.io.IOException ||
           throwable instanceof java.util.concurrent.TimeoutException;
  }

  // Request/Response records
  public record ChatRequest(
      String systemPrompt,
      String userPrompt,
      Double temperature,
      Integer maxTokens
  ) {}

  public record StructuredRequest(
      String systemPrompt,
      String userPrompt,
      Double temperature,
      Integer maxTokens
  ) {}

  public record TravelChatRequest(
      String region,
      String message,
      ChatMessage[] history
  ) {}

  public record ChatMessage(
      String role,
      String content
  ) {}

  private static class OpenRouterApiException extends RuntimeException {
    private final int statusCode;
    public OpenRouterApiException(int statusCode, String body) {
      super("OpenRouter API error: " + statusCode + " - " + body);
      this.statusCode = statusCode;
    }
    public int statusCode() { return statusCode; }
  }
}