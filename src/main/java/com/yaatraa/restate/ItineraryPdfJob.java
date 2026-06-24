package com.yaatraa.restate;

import com.yaatraa.model.Booking;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.ItineraryRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.service.PdfItineraryService;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.ObjectContext;
import dev.restate.sdk.SharedObjectContext;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.annotation.Shared;
import dev.restate.sdk.common.StateKey;
import dev.restate.sdk.springboot.RestateVirtualObject;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateVirtualObject
public class ItineraryPdfJob {

  private static final Logger LOGGER = LoggerFactory.getLogger(ItineraryPdfJob.class);
  private static final StateKey<String> STATUS = StateKey.of("status", String.class);
  private static final StateKey<String> PDF_URL = StateKey.of("pdfUrl", String.class);

  private final BookingRepository bookingRepository;
  private final TripRepository tripRepository;
  private final ItineraryRepository itineraryRepository;
  private final PdfItineraryService pdfItineraryService;

  public ItineraryPdfJob(
      BookingRepository bookingRepository,
      TripRepository tripRepository,
      ItineraryRepository itineraryRepository,
      PdfItineraryService pdfItineraryService) {
    this.bookingRepository = bookingRepository;
    this.tripRepository = tripRepository;
    this.itineraryRepository = itineraryRepository;
    this.pdfItineraryService = pdfItineraryService;
  }

  @Handler
  public void generate(ObjectContext ctx, String bookingId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          ctx.set(STATUS, "RUNNING");
          Booking booking =
              bookingRepository
                  .findById(bookingId)
                  .orElseThrow(() -> new IllegalStateException("Booking not found"));
          Trip trip =
              tripRepository
                  .findById(booking.getTripId())
                  .orElseThrow(() -> new IllegalStateException("Trip not found"));
          Itinerary itinerary =
              itineraryRepository
                  .findById(trip.getSelectedPlanId())
                  .orElseThrow(() -> new IllegalStateException("Itinerary not found"));
          String pdfUrl = pdfItineraryService.generateAndStore(trip, itinerary, booking);
          booking.setItineraryPdfUrl(pdfUrl);
          bookingRepository.save(booking);
          ctx.set(PDF_URL, pdfUrl);
          ctx.set(STATUS, "COMPLETED");
          LOGGER.info("PDF generated for booking {}", bookingId);
        });
  }

  @Shared
  public Map<String, Object> getStatus(SharedObjectContext ctx) {
    Map<String, Object> result = new HashMap<>();
    result.put("bookingId", ctx.key());
    result.put("status", ctx.get(STATUS).orElse("PENDING"));
    result.put("pdfUrl", ctx.get(PDF_URL).orElse(null));
    return result;
  }
}
