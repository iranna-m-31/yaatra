package com.yaatraa.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Registers the in-process Restate handler with the Restate server on local startup.
 *
 * <p>In local mode the API and handler share one JVM ({@code @EnableRestate} on
 * {@link com.yaatraa.YaatraaApplication}). Restate still needs a deployment registration so it
 * knows how to reach handlers at {@code yaatraa.restate.deploy.uri}.
 */
@Component
@Profile({"local", "prod"})
@ConditionalOnProperty(name = "yaatraa.restate.auto-register", havingValue = "true", matchIfMissing = true)
public class LocalRestateDeploymentRegistrar {

  private static final Logger LOGGER = LoggerFactory.getLogger(LocalRestateDeploymentRegistrar.class);

  @Value("${restate.server.url}")
  private String restateServerUrl;

  @Value("${yaatraa.restate.deploy.uri}")
  private String deployUri;

  @EventListener(ApplicationReadyEvent.class)
  public void registerDeployment() {
    boolean ok = RestateRegistrationHelper.registerDeployment(restateServerUrl, deployUri, 5, 2000);
    if (ok) {
      LOGGER.info("Registered Restate deployment {} with {}", deployUri, restateServerUrl);
    } else {
      LOGGER.warn(
          "Could not register Restate deployment {} with {} — run ./scripts/register-restate.sh",
          deployUri,
          restateServerUrl);
    }
  }
}
