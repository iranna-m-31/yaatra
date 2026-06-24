package com.yaatraa.restate;

import com.yaatraa.model.Booking;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.Context;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.springboot.RestateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateService
public class BookingConfirmationSaga {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookingConfirmationSaga.class);

  private final BookingRepository bookingRepository;

  public BookingConfirmationSaga(BookingRepository bookingRepository) {
    this.bookingRepository = bookingRepository;
  }

  @Handler
  public void confirm(Context ctx, String bookingId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          Booking booking =
              bookingRepository
                  .findById(bookingId)
                  .orElseThrow(() -> new IllegalStateException("Booking not found"));
          booking.setStatus("CONFIRMED");
          bookingRepository.save(booking);
          LOGGER.info("Booking {} confirmed via saga", bookingId);
        });
  }

  @Handler
  public void partialConfirm(Context ctx, String bookingId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          Booking booking =
              bookingRepository
                  .findById(bookingId)
                  .orElseThrow(() -> new IllegalStateException("Booking not found"));
          booking.setStatus("PARTIALLY_CONFIRMED");
          bookingRepository.save(booking);
          LOGGER.info("Booking {} partially confirmed via saga", bookingId);
        });
  }
}
