package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.ServiceProviderService;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.repo.ServiceProviderRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("serviceProviderService")
public class ServiceProviderServiceImpl implements ServiceProviderService {

  private final ServiceProviderRepository serviceProviderRepository;

  public ServiceProviderServiceImpl(ServiceProviderRepository serviceProviderRepository) {
    this.serviceProviderRepository = serviceProviderRepository;
  }

  @Override
  public JsonApiResponseEntity<ServiceProvider> findAll(
      JsonApiServiceContext context, ServiceProvider entity) {
    List<ServiceProvider> providers = serviceProviderRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount((long) providers.size());
    return JsonApiResponseEntity.ofMany(providers, meta);
  }

  @Override
  public JsonApiResponseEntity<ServiceProvider> findById(
      JsonApiServiceContext context, ServiceProvider entity) {
    ServiceProvider provider =
        serviceProviderRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));
    return JsonApiResponseEntity.of(provider);
  }

  @Override
  public JsonApiResponseEntity<ServiceProvider> create(
      JsonApiServiceContext context, ServiceProvider entity) {
    entity.setId(UUID.randomUUID().toString());
    if (entity.getKycStatus() == null) entity.setKycStatus("PENDING");
    return JsonApiResponseEntity.created(serviceProviderRepository.save(entity));
  }

  @Override
  public JsonApiResponseEntity<ServiceProvider> update(
      JsonApiServiceContext context, ServiceProvider entity) {
    ServiceProvider existing =
        serviceProviderRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));
    if (entity.getBusinessName() != null) existing.setBusinessName(entity.getBusinessName());
    if (entity.getCategories() != null) existing.setCategories(entity.getCategories());
    if (entity.getRegion() != null) existing.setRegion(entity.getRegion());
    if (entity.getLatitude() != null) existing.setLatitude(entity.getLatitude());
    if (entity.getLongitude() != null) existing.setLongitude(entity.getLongitude());
    if (entity.getServiceRadiusKm() != null) existing.setServiceRadiusKm(entity.getServiceRadiusKm());
    if (entity.getKycStatus() != null) existing.setKycStatus(entity.getKycStatus());
    if (entity.getBasePrice() != null) existing.setBasePrice(entity.getBasePrice());
    if (entity.getCapacity() != null) existing.setCapacity(entity.getCapacity());
    existing.setActive(entity.isActive());
    return JsonApiResponseEntity.of(serviceProviderRepository.save(existing));
  }

  @Override
  public JsonApiResponseEntity<ServiceProvider> delete(
      JsonApiServiceContext context, ServiceProvider entity) {
    serviceProviderRepository.deleteById(context.getPathVariable("id"));
    return JsonApiResponseEntity.noContentTyped();
  }
}
