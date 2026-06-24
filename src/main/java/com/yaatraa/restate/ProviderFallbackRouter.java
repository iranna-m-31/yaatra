package com.yaatraa.restate;

import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.Trip;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateService
public class ProviderFallbackRouter {

  private static final Logger LOGGER = LoggerFactory.getLogger(ProviderFallbackRouter.class);

  private final BookingRequestRepository bookingRequestRepository;
  private final BookingRepository bookingRepository;
  private final TripRepository tripRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public ProviderFallbackRouter(
      BookingRequestRepository bookingRequestRepository,
      BookingRepository bookingRepository,
      TripRepository tripRepository,
      ServiceProviderRepository serviceProviderRepository) {
    this.bookingRequestRepository = bookingRequestRepository;
    this.bookingRepository = bookingRepository;
    this.tripRepository = tripRepository;
    this.serviceProviderRepository = serviceProviderRepository;
  }

  @Handler
  public void scheduleFallback(Context ctx, FallbackRequest request) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          ctx.sleep(Duration.ofMillis(request.delayMs()));
          route(ctx, request.requestId());
        });
  }

  @Handler
  public void route(Context ctx, String requestId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          BookingRequest existing =
              bookingRequestRepository
                  .findById(requestId)
                  .orElseThrow(() -> new IllegalStateException("Request not found"));
          if (!"PENDING".equals(existing.getStatus())) {
            return;
          }
          existing.setStatus("EXPIRED");
          bookingRequestRepository.save(existing);

          Booking booking =
              bookingRepository
                  .findById(existing.getBookingId())
                  .orElseThrow(() -> new IllegalStateException("Booking not found"));
          Trip trip =
              tripRepository
                  .findById(booking.getTripId())
                  .orElseThrow(() -> new IllegalStateException("Trip not found"));
          List<ServiceProvider> alternatives =
              serviceProviderRepository.findByRegionAndCategory(
                  trip.getDestinationRegion(), existing.getCategory(), null);
          for (ServiceProvider provider : alternatives) {
            if (provider.getId().equals(existing.getProviderId())) {
              continue;
            }
            BookingRequest fallback =
                BookingRequest.builder()
                    .id(UUID.randomUUID().toString())
                    .bookingId(existing.getBookingId())
                    .providerId(provider.getId())
                    .category(existing.getCategory())
                    .status("PENDING")
                    .offeredPrice(provider.getBasePrice())
                    .slaDeadline(Instant.now().plus(Duration.ofHours(2)))
                    .build();
            bookingRequestRepository.save(fallback);
            ProviderRequestHandlerClient.fromContext(ctx, fallback.getId())
                .send()
                .processRequest(fallback.getId());
            LOGGER.info("Routed fallback request {} to provider {}", fallback.getId(), provider.getId());
            return;
          }
          LOGGER.warn("No fallback provider found for request {}", requestId);
        });
  }

  public record FallbackRequest(String requestId, long delayMs) {}
}
