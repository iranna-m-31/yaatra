package com.yaatraa;

import com.yaatraa.support.PostgresIntegrationTest;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class YaatraaIntegrationTest extends PostgresIntegrationTest {

  private static final String JSON_API = "application/vnd.api+json";
  private static final String PORTAL = "portal_id=yaatraa";

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void healthEndpoint() throws Exception {
    mockMvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
  }

  @Test
  void configsEndpoint() throws Exception {
    mockMvc
        .perform(get("/configs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.pilotRegions").isArray());
  }

  @Test
  void adminRegistrationForbidden() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"email":"hacker@test.com","password":"secret123","role":"ADMIN"}
                    """))
        .andExpect(status().isForbidden());
  }

  @Test
  void registerLoginAndListPlaces() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"email":"traveller@test.com","password":"secret123","displayName":"Arjun","role":"TRAVELLER"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.token").isNotEmpty());

    MvcResult login =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"email":"traveller@test.com","password":"secret123"}
                        """))
            .andExpect(status().isOk())
            .andReturn();

    String token = objectMapper.readTree(login.getResponse().getContentAsString()).get("token").asText();

    mockMvc
        .perform(
            get("/api/places?" + PORTAL + "&page[limit]=5")
                .header("Authorization", "Bearer " + token)
                .accept(JSON_API))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data").isArray());
  }

  @Test
  void createTripRequiresAuth() throws Exception {
    mockMvc
        .perform(
            post("/api/trips?" + PORTAL)
                .contentType(JSON_API)
                .content(
                    """
                    {"data":{"type":"trips","attributes":{"title":"Coorg trip","destinationRegion":"Coorg","days":3,"budgetTier":"standard","travelStyle":"mixed","groupSize":2}}}
                    """))
        .andExpect(status().isForbidden());
  }
}
