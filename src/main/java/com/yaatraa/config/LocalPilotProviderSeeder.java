package com.yaatraa.config;

import com.yaatraa.service.E2eProviderSync;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Restores pilot-region providers when the local DB was cleared (e.g. admin catalog tests). */
@Component
@Profile({"local", "prod"})
public class LocalPilotProviderSeeder {

  private static final Logger LOGGER = LoggerFactory.getLogger(LocalPilotProviderSeeder.class);

  private final E2eProviderSync e2eProviderSync;

  public LocalPilotProviderSeeder(E2eProviderSync e2eProviderSync) {
    this.e2eProviderSync = e2eProviderSync;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void seedIfMissing() {
    if (!e2eProviderSync.pilotProvidersMissing()) {
      return;
    }
    e2eProviderSync.ensurePilotSeedProviders();
    LOGGER.info("Restored pilot-region seed providers (Coorg, Ooty, Hampi, Mysuru)");
  }
}
