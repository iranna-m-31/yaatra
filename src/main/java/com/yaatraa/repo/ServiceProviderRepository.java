package com.yaatraa.repo;

import static generated.jooq.tables.ServiceProviders.SERVICE_PROVIDERS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.ServiceProvider;
import generated.jooq.tables.records.ServiceProvidersRecord;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

@Repository
public class ServiceProviderRepository {

  private final DSLContext dsl;

  public ServiceProviderRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<ServiceProvider> findById(String id) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.ID.eq(id))
        .fetchOptional(RecordMappers::toServiceProvider);
  }

  public Optional<ServiceProvider> findByUserId(String userId) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.USER_ID.eq(userId))
        .fetchOptional(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findByKycStatus(String kycStatus, Pagination pagination) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.KYC_STATUS.eq(kycStatus))
        .orderBy(SERVICE_PROVIDERS.BUSINESS_NAME.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findAll(Pagination pagination) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findByRegionAndCategory(
      String region, String category, Pagination pagination) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.ACTIVE.isTrue())
        .and(SERVICE_PROVIDERS.KYC_STATUS.eq("APPROVED"))
        .and(SERVICE_PROVIDERS.REGION.eq(region))
        .and(SERVICE_PROVIDERS.CATEGORIES.contains(new String[]{category}))
        .orderBy(SERVICE_PROVIDERS.ID.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toServiceProvider);
  }

  public Optional<ServiceProvider> findClaimableSeedProvider(String region, String category) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.REGION.eq(region))
        .and(SERVICE_PROVIDERS.CATEGORIES.contains(new String[]{category}))
        .and(SERVICE_PROVIDERS.USER_ID.like("seed-user%"))
        .orderBy(SERVICE_PROVIDERS.ID.asc())
        .limit(1)
        .fetchOptional(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findActiveByRegion(String region, Pagination pagination) {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.ACTIVE.isTrue())
        .and(SERVICE_PROVIDERS.KYC_STATUS.eq("APPROVED"))
        .and(SERVICE_PROVIDERS.REGION.eq(region))
        .orderBy(SERVICE_PROVIDERS.CATEGORY.asc(), SERVICE_PROVIDERS.BUSINESS_NAME.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findNearby(
      double lat, double lon, String category, double radiusKm, Pagination pagination) {
    var distance = JooqSupport.haversineKm(lat, lon, SERVICE_PROVIDERS.LATITUDE, SERVICE_PROVIDERS.LONGITUDE);
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.ACTIVE.isTrue())
        .and(SERVICE_PROVIDERS.CATEGORIES.contains(new String[]{category}))
        .and(distance.le(SERVICE_PROVIDERS.SERVICE_RADIUS_KM))
        .orderBy(SERVICE_PROVIDERS.BASE_PRICE.asc())
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toServiceProvider);
  }

  public List<ServiceProvider> findAllApproved() {
    return dsl.selectFrom(SERVICE_PROVIDERS)
        .where(SERVICE_PROVIDERS.ACTIVE.isTrue())
        .and(SERVICE_PROVIDERS.KYC_STATUS.eq("APPROVED"))
        .fetch(RecordMappers::toServiceProvider);
  }

  public ServiceProvider save(ServiceProvider provider) {
    if (findById(provider.getId()).isPresent()) {
      dsl.update(SERVICE_PROVIDERS)
          .set(SERVICE_PROVIDERS.USER_ID, provider.getUserId())
          .set(SERVICE_PROVIDERS.BUSINESS_NAME, provider.getBusinessName())
          .set(SERVICE_PROVIDERS.CATEGORIES, provider.getCategories() != null ? provider.getCategories().toArray(new String[0]) : new String[0])
          .set(SERVICE_PROVIDERS.REGION, provider.getRegion())
          .set(SERVICE_PROVIDERS.LATITUDE, provider.getLatitude())
          .set(SERVICE_PROVIDERS.LONGITUDE, provider.getLongitude())
          .set(SERVICE_PROVIDERS.SERVICE_RADIUS_KM, provider.getServiceRadiusKm())
          .set(SERVICE_PROVIDERS.KYC_STATUS, provider.getKycStatus())
          .set(
              SERVICE_PROVIDERS.BASE_PRICE,
              provider.getBasePrice() != null ? provider.getBasePrice() : BigDecimal.ZERO)
          .set(SERVICE_PROVIDERS.CAPACITY, provider.getCapacity())
          .set(SERVICE_PROVIDERS.ACTIVE, provider.isActive())
          .set(SERVICE_PROVIDERS.ONBOARDING_STEP, provider.getOnboardingStep())
          .where(SERVICE_PROVIDERS.ID.eq(provider.getId()))
          .execute();
    } else {
      ServiceProvidersRecord record = dsl.newRecord(SERVICE_PROVIDERS);
      record.setId(provider.getId());
      record.setUserId(provider.getUserId());
      record.setBusinessName(provider.getBusinessName());
      record.setCategories(provider.getCategories() != null ? provider.getCategories().toArray(new String[0]) : new String[0]);
      record.setRegion(provider.getRegion());
      record.setLatitude(provider.getLatitude());
      record.setLongitude(provider.getLongitude());
      record.setServiceRadiusKm(provider.getServiceRadiusKm());
      record.setKycStatus(provider.getKycStatus());
      record.setBasePrice(provider.getBasePrice() != null ? provider.getBasePrice() : BigDecimal.ZERO);
      record.setCapacity(provider.getCapacity());
      record.setActive(provider.isActive());
      record.setOnboardingStep(provider.getOnboardingStep());
      record.insert();
    }
    return provider;
  }

  public void deleteById(String id) {
    dsl.deleteFrom(SERVICE_PROVIDERS).where(SERVICE_PROVIDERS.ID.eq(id)).execute();
  }

  public int findOnboardingStep(String providerId) {
    Integer step =
        dsl.select(DSL.field("onboarding_step", Integer.class))
            .from(SERVICE_PROVIDERS)
            .where(SERVICE_PROVIDERS.ID.eq(providerId))
            .fetchOne(DSL.field("onboarding_step", Integer.class));
    return step != null ? step : 0;
  }

  public void updateOnboardingStep(String providerId, int step) {
    dsl.update(SERVICE_PROVIDERS)
        .set(DSL.field("onboarding_step", Integer.class), step)
        .where(SERVICE_PROVIDERS.ID.eq(providerId))
        .execute();
  }
}
