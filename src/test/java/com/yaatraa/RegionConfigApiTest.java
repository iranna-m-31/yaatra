package com.yaatraa;

import com.yaatraa.support.PostgresIntegrationTest;
import com.yaatraa.support.TestAuthSupport;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class RegionConfigApiTest extends PostgresIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void listAllRegionsIncludesSeededLiveRegions() throws Exception {
    mockMvc
        .perform(get("/api/config/regions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.states").isArray())
        .andExpect(jsonPath("$.regions").isArray())
        .andExpect(jsonPath("$.regions[?(@.name == 'Coorg')].status").value("LIVE"))
        .andExpect(jsonPath("$.regions[?(@.name == 'Mysuru')].status").value("LIVE"));
  }

  @Test
  void filterRegionsByStateAndStatus() throws Exception {
    mockMvc
        .perform(get("/api/config/regions").param("state", "Karnataka").param("status", "LIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.regions[?(@.name == 'Coorg')]").exists())
        .andExpect(jsonPath("$.regions[?(@.name == 'Mysuru')]").exists());
  }

  @Test
  void configsPilotRegionsFromDatabase() throws Exception {
    mockMvc
        .perform(get("/configs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.pilotRegions", hasItem("Coorg")))
        .andExpect(jsonPath("$.pilotRegions", hasItem("Mysuru")))
        .andExpect(jsonPath("$.features.itineraryAi").value(true));
  }

  @Test
  void featuresEndpointReportsAiFlags() throws Exception {
    mockMvc
        .perform(get("/api/config/features"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.aiEnrichment").value(false))
        .andExpect(jsonPath("$.aiChat").value(false));
  }

  @Test
  void nearbyProvidersForCoorg() throws Exception {
    mockMvc
        .perform(get("/api/providers/nearby").param("region", "Coorg"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.region").value("Coorg"))
        .andExpect(jsonPath("$.providers").isArray())
        .andExpect(jsonPath("$.providers.length()").value(greaterThanOrEqualTo(1)));
  }

  @Test
  void nearbyProvidersForMysuru() throws Exception {
    mockMvc
        .perform(get("/api/providers/nearby").param("region", "Mysuru"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.providers[?(@.businessName == 'Mysuru Royal Retreat')]").exists());
  }
}

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCatalogApiTest extends PostgresIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void catalogCrudRequiresAdmin() throws Exception {
    mockMvc.perform(get("/api/admin/catalog/regions")).andExpect(status().isForbidden());
  }

  @Test
  void adminCatalogRegionAndPlaceLifecycle() throws Exception {
    String token = TestAuthSupport.adminToken(mockMvc, objectMapper);

    mockMvc
        .perform(
            post("/api/admin/catalog/regions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"E2E Testville","state":"Karnataka","centroidLat":12.9,"centroidLng":77.5,"defaultRadiusKm":20,"status":"PREVIEW"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("E2E Testville"))
        .andExpect(jsonPath("$.status").value("PREVIEW"));

    mockMvc
        .perform(
            get("/api/admin/catalog/regions").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.regions[?(@.name == 'E2E Testville')]").exists());

    mockMvc
        .perform(
            patch("/api/admin/catalog/regions/region-e2e-testville")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"LIVE\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("LIVE"));

    mockMvc
        .perform(
            post("/api/admin/catalog/places")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"Test Falls","category":"VIEWPOINT","region":"E2E Testville","latitude":12.91,"longitude":77.51,"entryFee":0}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Test Falls"));

    mockMvc
        .perform(
            get("/api/admin/catalog/places").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.places[?(@.name == 'Test Falls')]").exists());

    mockMvc
        .perform(
            post("/api/admin/catalog/places/import")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"places":[{"name":"Imported Spot","category":"TEMPLE","region":"E2E Testville","latitude":12.92,"longitude":77.52,"entryFee":10}]}
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.imported").value(1));

    mockMvc
        .perform(
            post("/api/admin/catalog/places/import-csv")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"csv":"name,category,region,latitude,longitude,entryFee\\nCsv Spot,TEMPLE,E2E Testville,12.93,77.53,5"}
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.imported").value(1));

    mockMvc
        .perform(get("/api/config/regions").param("status", "LIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.regions[?(@.name == 'E2E Testville')]").exists());

    mockMvc
        .perform(
            delete("/api/admin/catalog/regions/region-e2e-testville")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
  }
}
