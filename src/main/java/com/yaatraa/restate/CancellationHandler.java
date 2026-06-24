package com.yaatraa.restate;

import com.yaatraa.model.Booking;
import com.yaatraa.model.Cancellation;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.CancellationRepository;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateService
public class CancellationHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(CancellationHandler.class);

  private final CancellationRepository cancellationRepository;
  private final BookingRepository bookingRepository;

  public CancellationHandler(
      CancellationRepository cancellationRepository, BookingRepository bookingRepository) {
    this.cancellationRepository = cancellationRepository;
    this.bookingRepository = bookingRepository;
  }

  @Handler
  public void processCancellation(Context ctx, String cancellationOrBookingId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          Cancellation cancellation =
              cancellationRepository
                  .findById(cancellationOrBookingId)
                  .orElseGet(
                      () ->
                          cancellationRepository
                              .findByBookingId(cancellationOrBookingId)
                              .orElse(null));
          if (cancellation == null) {
            Booking booking =
                bookingRepository
                    .findById(cancellationOrBookingId)
                    .orElseThrow(() -> new IllegalStateException("Booking not found"));
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);
            LOGGER.info("Booking {} cancelled", booking.getId());
            return;
          }
          cancellation.setStatus("COMPLETED");
          cancellationRepository.save(cancellation);
          bookingRepository
              .findById(cancellation.getBookingId())
              .ifPresent(
                  booking -> {
                    booking.setStatus("CANCELLED");
                    bookingRepository.save(booking);
                  });
          LOGGER.info("Cancellation {} processed", cancellation.getId());
        });
  }
}
