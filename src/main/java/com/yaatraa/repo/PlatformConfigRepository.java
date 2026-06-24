package com.yaatraa.repo;

import static generated.jooq.tables.BookingRequests.BOOKING_REQUESTS;
import static generated.jooq.tables.Bookings.BOOKINGS;
import static generated.jooq.tables.Itineraries.ITINERARIES;
import static generated.jooq.tables.PlatformConfig.PLATFORM_CONFIG;
import static generated.jooq.tables.ServiceProviders.SERVICE_PROVIDERS;
import static generated.jooq.tables.Trips.TRIPS;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class PlatformConfigRepository {

  private final DSLContext dsl;

  public PlatformConfigRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<String> getConfigValue(String configKey) {
    return dsl.select(PLATFORM_CONFIG.CONFIG_VALUE)
        .from(PLATFORM_CONFIG)
        .where(PLATFORM_CONFIG.CONFIG_KEY.eq(configKey))
        .fetchOptional(PLATFORM_CONFIG.CONFIG_VALUE);
  }

  public void updateConfigValue(String configKey, String configValue) {
    dsl.update(PLATFORM_CONFIG)
        .set(PLATFORM_CONFIG.CONFIG_VALUE, configValue)
        .where(PLATFORM_CONFIG.CONFIG_KEY.eq(configKey))
        .execute();
  }

  public List<Map<String, String>> findProvidersByKycStatus(String kycStatus) {
    return dsl.select(
            SERVICE_PROVIDERS.ID,
            SERVICE_PROVIDERS.BUSINESS_NAME,
            SERVICE_PROVIDERS.CATEGORY,
            SERVICE_PROVIDERS.REGION,
            SERVICE_PROVIDERS.KYC_STATUS)
        .from(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.KYC_STATUS.eq(kycStatus))
        .orderBy(SERVICE_PROVIDERS.BUSINESS_NAME.asc())
        .fetch(
            record ->
                Map.of(
                    "id", record.get(SERVICE_PROVIDERS.ID),
                    "businessName", record.get(SERVICE_PROVIDERS.BUSINESS_NAME),
                    "category", record.get(SERVICE_PROVIDERS.CATEGORY),
                    "region", record.get(SERVICE_PROVIDERS.REGION),
                    "kycStatus", record.get(SERVICE_PROVIDERS.KYC_STATUS)));
  }

  public void updateProviderKycStatus(String providerId, String kycStatus) {
    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.KYC_STATUS, kycStatus)
        .set(SERVICE_PROVIDERS.ACTIVE, "APPROVED".equalsIgnoreCase(kycStatus))
        .where(SERVICE_PROVIDERS.ID.eq(providerId))
        .execute();
  }

  public void updateProviderActive(String providerId, boolean active) {
    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.ACTIVE, active)
        .where(SERVICE_PROVIDERS.ID.eq(providerId))
        .execute();
  }

  public void resetE2eData() {
    dsl.deleteFrom(BOOKING_REQUESTS).execute();
    dsl.deleteFrom(BOOKINGS).execute();
    dsl.deleteFrom(ITINERARIES).execute();
    dsl.deleteFrom(TRIPS).execute();
  }
}
