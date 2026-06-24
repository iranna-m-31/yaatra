package com.yaatraa.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public final class TestAuthSupport {

  private TestAuthSupport() {}

  public static String login(
      MockMvc mockMvc, ObjectMapper objectMapper, String email, String password)
      throws Exception {
    MvcResult login =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"email":"%s","password":"%s"}
                        """
                            .formatted(email, password)))
            .andExpect(status().isOk())
            .andReturn();
    JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
    return body.get("token").asText();
  }

  public static String adminToken(MockMvc mockMvc, ObjectMapper objectMapper) throws Exception {
    return login(mockMvc, objectMapper, "e2e-admin@test.com", "E2eTestPass123!");
  }

  public static String registerTraveller(
      MockMvc mockMvc, ObjectMapper objectMapper, String email, String password)
      throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"email":"%s","password":"%s","displayName":"Test User","role":"TRAVELLER"}
                    """
                        .formatted(email, password)))
        .andExpect(status().isCreated());
    return login(mockMvc, objectMapper, email, password);
  }
}
