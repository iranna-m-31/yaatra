package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.AtomicTripService;
import com.yaatraa.api.BookingService;
import com.yaatraa.model.Booking;
import com.yaatraa.model.Trip;
import com.yaatraa.restate.ProviderDispatchOrchestratorClient;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.security.UserPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("bookingService")
public class BookingServiceImpl implements BookingService {

  private final BookingRepository bookingRepository;
  private final TripRepository tripRepository;
  private final ObjectProvider<ProviderDispatchOrchestratorClient.IngressClient> dispatchClient;
  private final AtomicTripService atomicTripService;
  private final ProviderDispatchService providerDispatchService;

  public BookingServiceImpl(
      BookingRepository bookingRepository,
      TripRepository tripRepository,
      ObjectProvider<ProviderDispatchOrchestratorClient.IngressClient> dispatchClient,
      AtomicTripService atomicTripService,
      ProviderDispatchService providerDispatchService) {
    this.bookingRepository = bookingRepository;
    this.tripRepository = tripRepository;
    this.dispatchClient = dispatchClient;
    this.atomicTripService = atomicTripService;
    this.providerDispatchService = providerDispatchService;
  }

  @Override
  public JsonApiResponseEntity<Booking> findAll(JsonApiServiceContext context, Booking entity) {
    UserPrincipal principal = currentUser();
    List<Booking> bookings =
        principal != null
            ? bookingRepository.findByUserId(principal.getId(), context.getPagination())
            : List.of();
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount((long) bookings.size());
    return JsonApiResponseEntity.ofMany(bookings, meta);
  }

  @Override
  public JsonApiResponseEntity<Booking> findById(JsonApiServiceContext context, Booking entity) {
    Booking booking =
        bookingRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    return JsonApiResponseEntity.of(booking);
  }

  @Override
  public JsonApiResponseEntity<Booking> create(JsonApiServiceContext context, Booking entity) {
    UserPrincipal principal = currentUser();
    Trip trip =
        tripRepository
            .findById(entity.getTripId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    Booking booking =
        Booking.builder()
            .id(UUID.randomUUID().toString())
            .tripId(entity.getTripId())
            .userId(principal != null ? principal.getId() : entity.getUserId())
            .status("DRAFT")
            .travelStartDate(entity.getTravelStartDate())
            .build();
    trip.setStatus("DISPATCHING");
    tripRepository.save(trip);
    return JsonApiResponseEntity.created(bookingRepository.save(booking));
  }

  @Override
  public JsonApiResponseEntity<Booking> update(JsonApiServiceContext context, Booking entity) {
    Booking existing =
        bookingRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    if (entity.getStatus() != null) existing.setStatus(entity.getStatus());
    if (entity.getTravelStartDate() != null) {
      existing.setTravelStartDate(entity.getTravelStartDate());
    }
    if (entity.getItineraryPdfUrl() != null) {
      existing.setItineraryPdfUrl(entity.getItineraryPdfUrl());
    }
    return JsonApiResponseEntity.of(bookingRepository.save(existing));
  }

  @Override
  public JsonApiResponseEntity<Booking> dispatch(JsonApiServiceContext context, Booking entity) {
    String bookingId = context.getPathVariable("id");
    bookingRepository
        .findById(bookingId)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    try {
      dispatchClient.ifAvailable(
          client -> {
            client.send().dispatch(bookingId);
          });
      if (dispatchClient.getIfAvailable() == null) {
        org.slf4j.LoggerFactory.getLogger(BookingServiceImpl.class)
            .warn("Restate client unavailable — using sync dispatch for {}", bookingId);
        providerDispatchService.dispatchBooking(bookingId);
      }
    } catch (ResponseStatusException ex) {
      throw ex;
    } catch (Exception ex) {
      org.slf4j.LoggerFactory.getLogger(BookingServiceImpl.class)
          .warn("restateFallback=true Restate dispatch failed for {}, falling back to sync", bookingId, ex);
      try {
        providerDispatchService.dispatchBooking(bookingId);
      } catch (IllegalStateException syncEx) {
        throw dispatchError(syncEx);
      }
    }
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    return JsonApiResponseEntity.of(booking);
  }

  @Override
  public JsonApiResponseEntity<Booking> partialConfirm(
      JsonApiServiceContext context, Booking entity) {
    if (entity == null || entity.getId() == null) {
      entity = Booking.builder().id(context.getPathVariable("id")).build();
    }
    return atomicTripService.partialConfirm(context, entity);
  }

  @Override
  public JsonApiResponseEntity<Booking> cancel(JsonApiServiceContext context, Booking entity) {
    if (entity == null || entity.getId() == null) {
      entity = Booking.builder().id(context.getPathVariable("id")).build();
    }
    return atomicTripService.cancel(context, entity);
  }

  private ResponseStatusException dispatchError(IllegalStateException ex) {
    String message = ex.getMessage() != null ? ex.getMessage() : "Dispatch failed";
    if (message.startsWith("No providers for region ")) {
      String region = message.substring("No providers for region ".length());
      return new ResponseStatusException(
          HttpStatus.UNPROCESSABLE_ENTITY,
          "No verified providers in " + region + " yet — booking cannot be dispatched");
    }
    return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message);
  }

  private UserPrincipal currentUser() {
    if (SecurityContextHolder.getContext().getAuthentication() != null
        && SecurityContextHolder.getContext().getAuthentication().getPrincipal()
            instanceof UserPrincipal principal) {
      return principal;
    }
    return null;
  }
}
