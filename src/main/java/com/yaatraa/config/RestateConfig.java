package com.yaatraa.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.yaatraa.restate.AiAgentServiceClient;
import com.yaatraa.restate.BookingConfirmationSagaClient;
import com.yaatraa.restate.CancellationHandlerClient;
import com.yaatraa.restate.OverpassSyncServiceClient;
import com.yaatraa.restate.ProviderDispatchOrchestratorClient;
import com.yaatraa.restate.ProviderFallbackRouterClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RestateConfig {

  @Value("${restate.client.base-uri}")
  private String restateIngressUrl;

  @Bean
  public ObjectMapper objectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    return mapper;
  }

  @Bean
  public ProviderDispatchOrchestratorClient.IngressClient providerDispatchClient() {
    return ProviderDispatchOrchestratorClient.connect(restateIngressUrl);
  }

  @Bean
  public BookingConfirmationSagaClient.IngressClient bookingConfirmationSagaClient() {
    return BookingConfirmationSagaClient.connect(restateIngressUrl);
  }

  @Bean
  public ProviderFallbackRouterClient.IngressClient providerFallbackRouterClient() {
    return ProviderFallbackRouterClient.connect(restateIngressUrl);
  }

  @Bean
  public CancellationHandlerClient.IngressClient cancellationHandlerClient() {
    return CancellationHandlerClient.connect(restateIngressUrl);
  }

  @Bean
  public AiAgentServiceClient.IngressClient aiAgentClient() {
    return AiAgentServiceClient.connect(restateIngressUrl);
  }

  @Bean
  public OverpassSyncServiceClient.IngressClient overpassSyncClient() {
    return OverpassSyncServiceClient.connect(restateIngressUrl);
  }
}
