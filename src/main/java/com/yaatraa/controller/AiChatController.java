package com.yaatraa.controller;

import com.yaatraa.service.LocalAiAssistantService;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

  private final ChatClient chatClient;
  private final LocalAiAssistantService localAiAssistant;
  private final boolean enabled;

  public AiChatController(
      @Value("${yaatraa.ai.enabled:true}") boolean enabled,
      org.springframework.beans.factory.ObjectProvider<ChatModel> chatModelProvider,
      LocalAiAssistantService localAiAssistant) {
    this.enabled = enabled;
    this.localAiAssistant = localAiAssistant;
    ChatModel chatModel = chatModelProvider.getIfAvailable();
    if (enabled && chatModel != null) {
      this.chatClient = ChatClient.builder(chatModel).build();
    } else {
      this.chatClient = null;
    }
  }

  @PostMapping("/chat")
  public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
    String message = body.getOrDefault("message", "");
    String region = body.getOrDefault("region", "Coorg");
    if (message.isBlank()) {
      return ResponseEntity.badRequest().body(Map.of("reply", "Please enter a question."));
    }
    if (message.length() > 2000) {
      return ResponseEntity.badRequest()
          .body(Map.of("reply", "Message too long (max 2000 characters)."));
    }
    if (chatClient != null) {
      try {
        String prompt =
            """
            You are Yaatraa travel assistant for %s, India. Answer briefly (2-3 sentences).
            User question: %s
            """
                .formatted(region, message);
        String reply = chatClient.prompt().user(prompt).call().content();
        return ResponseEntity.ok(Map.of("reply", reply != null ? reply.trim() : "", "source", "gemini"));
      } catch (Exception ex) {
        return ResponseEntity.ok(
            Map.of("reply", localAiAssistant.reply(region, message), "source", "local"));
      }
    }
    return ResponseEntity.ok(
        Map.of("reply", localAiAssistant.reply(region, message), "source", "local"));
  }
}
