package com.yaatraa.service;

import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.Trip;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.repo.TripRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProviderDispatchService {

  private static final Logger LOGGER = LoggerFactory.getLogger(ProviderDispatchService.class);
  private static final Duration SLA = Duration.ofHours(2);

  private final BookingRepository bookingRepository;
  private final TripRepository tripRepository;
  private final ServiceProviderRepository serviceProviderRepository;
  private final BookingRequestRepository bookingRequestRepository;

  public ProviderDispatchService(
      BookingRepository bookingRepository,
      TripRepository tripRepository,
      ServiceProviderRepository serviceProviderRepository,
      BookingRequestRepository bookingRequestRepository) {
    this.bookingRepository = bookingRepository;
    this.tripRepository = tripRepository;
    this.serviceProviderRepository = serviceProviderRepository;
    this.bookingRequestRepository = bookingRequestRepository;
  }

  public void dispatchBooking(String bookingId) {
    if (!bookingRequestRepository.findByBookingId(bookingId).isEmpty()) {
      LOGGER.debug("Booking {} already has provider requests", bookingId);
      return;
    }
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> new IllegalStateException("Booking not found: " + bookingId));
    Trip trip =
        tripRepository
            .findById(booking.getTripId())
            .orElseThrow(() -> new IllegalStateException("Trip not found"));
    List<ServiceProvider> providers = new ArrayList<>();
    serviceProviderRepository
        .findByRegionAndCategory(trip.getDestinationRegion(), "STAY", null)
        .stream()
        .filter(p -> p.getCategories() != null && p.getCategories().contains("STAY"))
        .findFirst()
        .ifPresent(providers::add);
    serviceProviderRepository
        .findByRegionAndCategory(trip.getDestinationRegion(), "TRANSPORT", null)
        .stream()
        .filter(p -> p.getCategories() != null && p.getCategories().contains("TRANSPORT"))
        .findFirst()
        .ifPresent(providers::add);
    if (providers.isEmpty()) {
      throw new IllegalStateException("No providers for region " + trip.getDestinationRegion());
    }
    for (ServiceProvider provider : providers) {
      String category = "STAY";
      if (provider.getCategories() != null && provider.getCategories().contains("TRANSPORT")) {
        category = "TRANSPORT";
      }
      BookingRequest request =
          BookingRequest.builder()
              .id(UUID.randomUUID().toString())
              .bookingId(bookingId)
              .providerId(provider.getId())
              .category(category)
              .status("PENDING")
              .offeredPrice(provider.getBasePrice())
              .slaDeadline(Instant.now().plus(SLA))
              .build();
      bookingRequestRepository.save(request);
    }
    booking.setStatus("DISPATCHING");
    bookingRepository.save(booking);
    LOGGER.info("Dispatched {} provider requests for booking {}", providers.size(), bookingId);
  }
}
