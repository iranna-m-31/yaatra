package com.yaatraa;

import com.yaatraa.support.PostgresIntegrationTest;
import com.yaatraa.support.TestAuthSupport;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class AdminControllerApiTest extends PostgresIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void adminEndpointsRequireAuth() throws Exception {
    mockMvc.perform(get("/api/admin/providers")).andExpect(status().isForbidden());
    mockMvc.perform(post("/api/admin/e2e/reset")).andExpect(status().isForbidden());
  }

  @Test
  void adminCanListProvidersAndResetE2e() throws Exception {
    String token = TestAuthSupport.adminToken(mockMvc, objectMapper);
    mockMvc
        .perform(
            get("/api/admin/providers?kycStatus=APPROVED")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.providers").isArray());

    mockMvc
        .perform(
            post("/api/admin/e2e/reset").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("reset"));
  }

  @Test
  void adminCanPatchProviderKyc() throws Exception {
    String token = TestAuthSupport.adminToken(mockMvc, objectMapper);
    mockMvc
        .perform(
            patch("/api/admin/providers/prov-coorg-stay-01/kyc")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"kycStatus\":\"APPROVED\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.kycStatus").value("APPROVED"));
  }
}
