package com.yaatraa.service;

import static generated.jooq.tables.ServiceProviders.SERVICE_PROVIDERS;
import static generated.jooq.tables.Users.USERS;

import org.jooq.DSLContext;
import org.springframework.stereotype.Service;

@Service
public class E2eProviderSync {

  private static final String COORG = "Coorg";
  private static final String STAY_SEED = "prov-coorg-stay-01";
  private static final String TRANSPORT_SEED = "prov-coorg-trans-01";
  private static final String TRANSPORT_FALLBACK = "prov-coorg-trans-02";

  private final DSLContext dsl;

  public E2eProviderSync(DSLContext dsl) {
    this.dsl = dsl;
  }

  /** Restores canonical seed providers for all pilot regions (upsert). */
  public void ensurePilotSeedProviders() {
    dsl.execute(
        """
        INSERT INTO service_providers (id, user_id, business_name, category, region, latitude, longitude, service_radius_km, kyc_status, base_price, capacity, active) VALUES
        ('prov-coorg-stay-01', 'seed-user-1', 'Coorg Mist Homestay', 'STAY', 'Coorg', 12.4200, 75.7400, 20, 'APPROVED', 2500, 12, true),
        ('prov-coorg-trans-01', 'seed-user-3', 'Coorg Cab Services', 'TRANSPORT', 'Coorg', 12.4180, 75.7420, 50, 'APPROVED', 1800, 8, true),
        ('prov-coorg-trans-02', NULL, 'Coorg Shuttle Express', 'TRANSPORT', 'Coorg', 12.4150, 75.7450, 45, 'APPROVED', 1600, 6, false),
        ('prov-coorg-stay-pending', NULL, 'Coorg Valley Retreat', 'STAY', 'Coorg', 12.4220, 75.7380, 18, 'APPROVED', 2700, 10, false),
        ('prov-ooty-stay-01', 'seed-user-4', 'Nilgiri View Resort', 'STAY', 'Ooty', 11.5050, 76.6900, 20, 'APPROVED', 2800, 15, true),
        ('prov-ooty-stay-02', 'seed-user-5', 'Ooty Lake Lodge', 'STAY', 'Ooty', 11.5080, 76.6950, 15, 'APPROVED', 2200, 10, true),
        ('prov-ooty-trans-01', 'seed-user-6', 'Blue Mountain Cabs', 'TRANSPORT', 'Ooty', 11.5020, 76.6880, 40, 'APPROVED', 1500, 6, true),
        ('prov-hampi-stay-01', 'seed-user-7', 'Hampi Riverside Stay', 'STAY', 'Hampi', 15.3300, 76.4650, 15, 'APPROVED', 2000, 8, true),
        ('prov-hampi-stay-02', 'seed-user-8', 'Heritage Hampi Guesthouse', 'STAY', 'Hampi', 15.3380, 76.4700, 20, 'APPROVED', 1800, 12, true),
        ('prov-hampi-trans-01', 'seed-user-9', 'Hampi Explorer Tours', 'TRANSPORT', 'Hampi', 15.3350, 76.4600, 35, 'APPROVED', 1200, 5, true),
        ('prov-mysuru-stay-01', 'seed-user-10', 'Mysuru Royal Retreat', 'STAY', 'Mysuru', 12.2958, 76.6394, 20, 'APPROVED', 2400, 14, true),
        ('prov-mysuru-trans-01', 'seed-user-11', 'Mysuru City Cabs', 'TRANSPORT', 'Mysuru', 12.2980, 76.6420, 40, 'APPROVED', 1400, 6, true)
        ON CONFLICT (id) DO UPDATE SET
          business_name = EXCLUDED.business_name,
          category = EXCLUDED.category,
          region = EXCLUDED.region,
          latitude = EXCLUDED.latitude,
          longitude = EXCLUDED.longitude,
          service_radius_km = EXCLUDED.service_radius_km,
          kyc_status = EXCLUDED.kyc_status,
          base_price = EXCLUDED.base_price,
          capacity = EXCLUDED.capacity,
          active = EXCLUDED.active
        """);
  }

  public boolean pilotProvidersMissing() {
    for (String region : new String[] {"Coorg", "Ooty", "Hampi", "Mysuru"}) {
      if (activeApprovedCount(region, "STAY") == 0 || activeApprovedCount(region, "TRANSPORT") == 0) {
        return true;
      }
    }
    return false;
  }

  private int activeApprovedCount(String region, String category) {
    Integer count =
        dsl.selectCount()
            .from(SERVICE_PROVIDERS)
            .where(SERVICE_PROVIDERS.ACTIVE.isTrue())
            .and(SERVICE_PROVIDERS.KYC_STATUS.eq("APPROVED"))
            .and(SERVICE_PROVIDERS.REGION.eq(region))
            .and(SERVICE_PROVIDERS.CATEGORY.eq(category))
            .fetchOne(0, Integer.class);
    return count != null ? count : 0;
  }

  /** Ensures Playwright dispatch targets the seed providers linked to e2e test accounts. */
  public void syncCoorgProviders() {
    ensurePilotSeedProviders();

    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.USER_ID, (String) null)
        .set(SERVICE_PROVIDERS.ACTIVE, false)
        .where(SERVICE_PROVIDERS.REGION.eq(COORG))
        .and(SERVICE_PROVIDERS.ID.notIn(STAY_SEED, TRANSPORT_SEED, TRANSPORT_FALLBACK))
        .execute();

    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.KYC_STATUS, "APPROVED")
        .set(SERVICE_PROVIDERS.ACTIVE, true)
        .where(SERVICE_PROVIDERS.ID.in(STAY_SEED, TRANSPORT_SEED))
        .execute();

    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.KYC_STATUS, "APPROVED")
        .set(SERVICE_PROVIDERS.ACTIVE, false)
        .where(SERVICE_PROVIDERS.ID.in(TRANSPORT_FALLBACK, "prov-coorg-stay-pending"))
        .execute();

    linkUserToProvider("e2e-stay@test.com", STAY_SEED);
    linkUserToProvider("e2e-transport@test.com", TRANSPORT_SEED);
    linkUserToProvider("e2e-transport2@test.com", TRANSPORT_FALLBACK);
  }

  private void linkUserToProvider(String email, String providerId) {
    String userId =
        dsl.select(USERS.ID)
            .from(USERS)
            .where(USERS.EMAIL.eq(email.toLowerCase()))
            .fetchOne(USERS.ID);
    if (userId == null) {
      return;
    }
    dsl.update(SERVICE_PROVIDERS)
        .set(SERVICE_PROVIDERS.USER_ID, userId)
        .where(SERVICE_PROVIDERS.ID.eq(providerId))
        .execute();
  }
}
