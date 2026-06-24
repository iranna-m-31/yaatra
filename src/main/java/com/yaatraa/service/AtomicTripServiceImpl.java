package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.AtomicTripService;
import com.yaatraa.model.Booking;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.restate.BookingConfirmationSagaClient;
import com.yaatraa.restate.CancellationHandlerClient;
import com.yaatraa.restate.ProviderDispatchOrchestratorClient;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("atomicTripService")
public class AtomicTripServiceImpl implements AtomicTripService {

  private static final org.slf4j.Logger LOGGER =
      org.slf4j.LoggerFactory.getLogger(AtomicTripServiceImpl.class);

  private final BookingRepository bookingRepository;
  private final BookingRequestRepository bookingRequestRepository;
  private final TripRepository tripRepository;
  private final ItineraryRepository itineraryRepository;
  private final PdfItineraryService pdfItineraryService;
  private final ObjectProvider<BookingConfirmationSagaClient.IngressClient> confirmationClient;
  private final ObjectProvider<CancellationHandlerClient.IngressClient> cancellationClient;
  private final ObjectProvider<ProviderDispatchOrchestratorClient.IngressClient> dispatchClient;
  private final ProviderDispatchService providerDispatchService;

  public AtomicTripServiceImpl(
      BookingRepository bookingRepository,
      BookingRequestRepository bookingRequestRepository,
      TripRepository tripRepository,
      ItineraryRepository itineraryRepository,
      PdfItineraryService pdfItineraryService,
      ObjectProvider<BookingConfirmationSagaClient.IngressClient> confirmationClient,
      ObjectProvider<CancellationHandlerClient.IngressClient> cancellationClient,
      ObjectProvider<ProviderDispatchOrchestratorClient.IngressClient> dispatchClient,
      ProviderDispatchService providerDispatchService) {
    this.bookingRepository = bookingRepository;
    this.bookingRequestRepository = bookingRequestRepository;
    this.tripRepository = tripRepository;
    this.itineraryRepository = itineraryRepository;
    this.pdfItineraryService = pdfItineraryService;
    this.confirmationClient = confirmationClient;
    this.cancellationClient = cancellationClient;
    this.dispatchClient = dispatchClient;
    this.providerDispatchService = providerDispatchService;
  }

  @Override
  public JsonApiResponseEntity<Booking> confirm(JsonApiServiceContext context, Booking entity) {
    Booking booking = loadBooking(entity);
    long accepted =
        bookingRequestRepository.findByBookingId(booking.getId()).stream()
            .filter(r -> "ACCEPTED".equals(r.getStatus()))
            .count();
    if (accepted == 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No accepted provider requests");
    }
    booking.setStatus("CONFIRMED");
    booking.setConfirmedAt(Instant.now());
    attachPdfIfPossible(booking);
    bookingRepository.save(booking);
    updateTripStatus(booking.getTripId(), "CONFIRMED");
    try {
      confirmationClient.ifAvailable(client -> client.send().confirm(booking.getId()));
    } catch (Exception ex) {
      LOGGER.debug("Restate confirm notification skipped for {}", booking.getId(), ex);
    }
    return JsonApiResponseEntity.of(booking);
  }

  @Override
  public JsonApiResponseEntity<Booking> confirmTrip(JsonApiServiceContext context, Trip entity) {
    if (entity == null || entity.getId() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trip id required");
    }
    Trip trip =
        tripRepository
            .findById(entity.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    if (entity.getSelectedPlanId() != null) {
      trip.setSelectedPlanId(entity.getSelectedPlanId());
      itineraryRepository.clearSelectedForTrip(trip.getId());
      itineraryRepository
          .findById(entity.getSelectedPlanId())
          .ifPresent(
              plan -> {
                plan.setSelected(true);
                itineraryRepository.save(plan);
              });
    }
    trip.setStatus("PLAN_SELECTED");
    tripRepository.save(trip);

    UserPrincipal principal = currentUser();
    Booking booking =
        Booking.builder()
            .id(UUID.randomUUID().toString())
            .tripId(trip.getId())
            .userId(principal != null ? principal.getId() : trip.getUserId())
            .status("DRAFT")
            .travelStartDate(Instant.now().plusSeconds(86400L * 7))
            .build();
    bookingRepository.save(booking);
    trip.setStatus("DISPATCHING");
    tripRepository.save(trip);
    try {
      dispatchClient.ifAvailable(client -> client.send().dispatch(booking.getId()));
    } catch (Exception ex) {
      LOGGER.warn("restateFallback=true Restate dispatch failed for {}, falling back to sync", booking.getId(), ex);
      providerDispatchService.dispatchBooking(booking.getId());
    }
    return JsonApiResponseEntity.created(booking);
  }

  @Override
  public JsonApiResponseEntity<Booking> partialConfirm(
      JsonApiServiceContext context, Booking entity) {
    Booking booking = loadBooking(entity);
    List<String> requestIds = readRequestIds(context);
    bookingRequestRepository.findByBookingId(booking.getId()).stream()
        .filter(r -> requestIds.isEmpty() || requestIds.contains(r.getId()))
        .filter(r -> "ACCEPTED".equals(r.getStatus()))
        .forEach(r -> r.setStatus("CONFIRMED_PARTIAL"));
    booking.setStatus("PARTIALLY_CONFIRMED");
    booking.setConfirmedAt(Instant.now());
    attachPdfIfPossible(booking);
    bookingRepository.save(booking);
    updateTripStatus(booking.getTripId(), "PARTIALLY_CONFIRMED");
    try {
      confirmationClient.ifAvailable(client -> client.send().partialConfirm(booking.getId()));
    } catch (Exception ex) {
      LOGGER.debug("Restate partial confirm notification skipped for {}", booking.getId(), ex);
    }
    return JsonApiResponseEntity.of(booking);
  }

  @Override
  public JsonApiResponseEntity<Booking> cancel(JsonApiServiceContext context, Booking entity) {
    Booking booking = loadBooking(entity);
    booking.setStatus("CANCELLED");
    bookingRepository.save(booking);
    updateTripStatus(booking.getTripId(), "CANCELLED");
    try {
      cancellationClient.ifAvailable(client -> client.send().processCancellation(booking.getId()));
    } catch (Exception ex) {
      LOGGER.debug("Restate cancellation notification skipped for {}", booking.getId(), ex);
    }
    return JsonApiResponseEntity.of(booking);
  }

  private Booking loadBooking(Booking entity) {
    if (entity == null || entity.getId() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking id required");
    }
    return bookingRepository
        .findById(entity.getId())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
  }

  private void attachPdfIfPossible(Booking booking) {
    Trip trip =
        tripRepository
            .findById(booking.getTripId())
            .orElse(null);
    if (trip == null || trip.getSelectedPlanId() == null) {
      return;
    }
    Itinerary itinerary = itineraryRepository.findById(trip.getSelectedPlanId()).orElse(null);
    if (itinerary == null) {
      return;
    }
    String pdfUrl = pdfItineraryService.generateAndStore(trip, itinerary, booking);
    if (pdfUrl != null) {
      booking.setItineraryPdfUrl(pdfUrl);
    }
  }

  private void updateTripStatus(String tripId, String status) {
    tripRepository.findById(tripId).ifPresent(trip -> {
      trip.setStatus(status);
      tripRepository.save(trip);
    });
  }

  private List<String> readRequestIds(JsonApiServiceContext context) {
    String[] values = context.getParams().get("requestIds");
    if (values == null || values.length == 0) {
      return List.of();
    }
    return List.of(values[0].split(","));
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
