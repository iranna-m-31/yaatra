package com.yaatraa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WebClientConfig {

  @Bean
  public RestClient osrmRestClient(@Value("${yaatraa.osrm.base-url:http://router.project-osrm.org}") String baseUrl) {
    return RestClient.builder().baseUrl(baseUrl).build();
  }

  @Bean
  public RestClient overpassRestClient(
      @Value("${yaatraa.overpass.base-url:https://overpass-api.de/api/interpreter}") String baseUrl) {
    return RestClient.builder().baseUrl(baseUrl).build();
  }
}
