package com.yaatraa.config;

import com.yaatraa.restate.BookingConfirmationSagaClient;
import com.yaatraa.restate.CancellationHandlerClient;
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
}
