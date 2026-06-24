package com.yaatraa.controller;

import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.Trip;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/booking-requests")
public class TravellerBookingRequestController {

  private final BookingRequestRepository bookingRequestRepository;
  private final BookingRepository bookingRepository;
  private final TripRepository tripRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public TravellerBookingRequestController(
      BookingRequestRepository bookingRequestRepository,
      BookingRepository bookingRepository,
      TripRepository tripRepository,
      ServiceProviderRepository serviceProviderRepository) {
    this.bookingRequestRepository = bookingRequestRepository;
    this.bookingRepository = bookingRepository;
    this.tripRepository = tripRepository;
    this.serviceProviderRepository = serviceProviderRepository;
  }

  @PostMapping("/{id}/traveller-reject")
  public ResponseEntity<Map<String, Object>> travellerReject(
      @PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
    if (principal == null || principal.getRole() != Role.TRAVELLER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Traveller access required");
    }
    BookingRequest request =
        bookingRequestRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
    if (!"ACCEPTED".equals(request.getStatus())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only accepted requests can be rejected");
    }
    Booking booking =
        bookingRepository
            .findById(request.getBookingId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    if (!principal.getId().equals(booking.getUserId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your booking");
    }
    request.setStatus("TRAVELLER_REJECTED");
    request.setRespondedAt(Instant.now());
    bookingRequestRepository.save(request);
    routeFallback(request, booking);
    return ResponseEntity.ok(Map.of("id", id, "status", "TRAVELLER_REJECTED"));
  }

  private void routeFallback(BookingRequest rejected, Booking booking) {
    Trip trip =
        tripRepository
            .findById(booking.getTripId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    var alternatives =
        serviceProviderRepository.findByRegionAndCategory(
            trip.getDestinationRegion(), rejected.getCategory(), null);
    for (ServiceProvider provider : alternatives) {
      if (provider.getId().equals(rejected.getProviderId())) continue;
      boolean exists =
          bookingRequestRepository.findByBookingId(booking.getId()).stream()
              .anyMatch(r -> provider.getId().equals(r.getProviderId()));
      if (exists) continue;
      BookingRequest fallback =
          BookingRequest.builder()
              .id(UUID.randomUUID().toString())
              .bookingId(booking.getId())
              .providerId(provider.getId())
              .category(rejected.getCategory())
              .status("PENDING")
              .offeredPrice(provider.getBasePrice())
              .slaDeadline(Instant.now().plus(Duration.ofHours(2)))
              .build();
      bookingRequestRepository.save(fallback);
      booking.setStatus("DISPATCHING");
      bookingRepository.save(booking);
      return;
    }
  }
}
