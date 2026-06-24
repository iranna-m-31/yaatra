package com.yaatraa;

import com.yaatraa.support.PostgresIntegrationTest;
import com.yaatraa.support.TestAuthSupport;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AiChatApiTest extends PostgresIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void localAssistantAnswersWithoutGemini() throws Exception {
    String token = TestAuthSupport.registerTraveller(mockMvc, objectMapper, "ai-chat@test.com", "secret123");
    mockMvc
        .perform(
            post("/api/ai/chat")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\":\"What temples should I visit?\",\"region\":\"Coorg\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.source").value("local"))
        .andExpect(jsonPath("$.reply", containsString("Coorg")));
  }
}
