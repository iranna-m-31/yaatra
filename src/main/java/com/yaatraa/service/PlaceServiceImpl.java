package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.PlaceService;
import com.yaatraa.model.Place;
import com.yaatraa.repo.PlaceRepository;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("placeService")
public class PlaceServiceImpl implements PlaceService {

  private final PlaceRepository placeRepository;
  private final OverpassClient overpassClient;

  public PlaceServiceImpl(PlaceRepository placeRepository, OverpassClient overpassClient) {
    this.placeRepository = placeRepository;
    this.overpassClient = overpassClient;
  }

  @Override
  public JsonApiResponseEntity<Place> findAll(JsonApiServiceContext context, Place entity) {
    List<Place> places = placeRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount(placeRepository.count());
    return JsonApiResponseEntity.ofMany(places, meta);
  }

  @Override
  public JsonApiResponseEntity<Place> findById(JsonApiServiceContext context, Place entity) {
    Place place =
        placeRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found"));
    return JsonApiResponseEntity.of(place);
  }

  @Override
  public JsonApiResponseEntity<Place> create(JsonApiServiceContext context, Place entity) {
    entity.setId(UUID.randomUUID().toString());
    return JsonApiResponseEntity.created(placeRepository.save(entity));
  }

  @Override
  public JsonApiResponseEntity<Place> update(JsonApiServiceContext context, Place entity) {
    Place existing =
        placeRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found"));
    if (entity.getName() != null) existing.setName(entity.getName());
    if (entity.getCategory() != null) existing.setCategory(entity.getCategory());
    if (entity.getRegion() != null) existing.setRegion(entity.getRegion());
    if (entity.getLatitude() != null) existing.setLatitude(entity.getLatitude());
    if (entity.getLongitude() != null) existing.setLongitude(entity.getLongitude());
    if (entity.getEntryFee() != null) existing.setEntryFee(entity.getEntryFee());
    if (entity.getPopularityScore() != null) existing.setPopularityScore(entity.getPopularityScore());
    if (entity.getDescription() != null) existing.setDescription(entity.getDescription());
    return JsonApiResponseEntity.of(placeRepository.save(existing));
  }

  @Override
  public JsonApiResponseEntity<Place> delete(JsonApiServiceContext context, Place entity) {
    placeRepository.deleteById(context.getPathVariable("id"));
    return JsonApiResponseEntity.noContentTyped();
  }

  @Override
  public JsonApiResponseEntity<Place> findNearby(JsonApiServiceContext context, Place entity) {
    double lat = parseDouble(context.getParams().get("lat"), entity != null ? entity.getLatitude() : null);
    double lon = parseDouble(context.getParams().get("lon"), entity != null ? entity.getLongitude() : null);
    double radius = parseDouble(context.getParams().get("radiusKm"), 15.0);
    List<Place> places = placeRepository.findNearby(lat, lon, radius, context.getPagination());
    overpassClient.queryPois(lat, lon, radius * 1000, entity != null ? entity.getCategory() : null);
    return JsonApiResponseEntity.ofMany(places);
  }

  @Override
  public JsonApiResponseEntity<Place> findMissedPlaces(JsonApiServiceContext context, Place entity) {
    Place anchor =
        placeRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found"));
    double lat = parseDouble(context.getParams().get("lat"), anchor.getLatitude());
    double lon = parseDouble(context.getParams().get("lon"), anchor.getLongitude());
    double radius = parseDouble(context.getParams().get("radiusKm"), 15.0);
    String exclude = firstParam(context.getParams().get("excludeIds"));
    List<String> excludeIds =
        exclude != null ? Arrays.stream(exclude.split(",")).map(String::trim).toList() : List.of();
    List<Place> places =
        placeRepository.findMissedAlongRoute(lat, lon, radius, excludeIds, context.getPagination());
    return JsonApiResponseEntity.ofMany(places);
  }

  private static double parseDouble(String[] values, Double fallback) {
    if (values != null && values.length > 0) {
      return Double.parseDouble(values[0]);
    }
    return fallback != null ? fallback : 0.0;
  }

  private static String firstParam(String[] values) {
    return values != null && values.length > 0 ? values[0] : null;
  }
}
