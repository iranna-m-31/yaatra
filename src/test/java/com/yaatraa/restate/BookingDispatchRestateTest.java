package com.yaatraa.restate;

import static org.assertj.core.api.Assertions.assertThat;

import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.Trip;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.TripRepository;
import com.yaatraa.service.ProviderDispatchService;
import com.yaatraa.support.PostgresIntegrationTest;
import dev.restate.client.Client;
import dev.restate.sdk.testing.BindService;
import dev.restate.sdk.testing.RestateClient;
import dev.restate.sdk.testing.RestateTest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@RestateTest
class BookingDispatchRestateTest extends PostgresIntegrationTest {

  @Autowired private TripRepository tripRepository;
  @Autowired private BookingRepository bookingRepository;
  @Autowired private BookingRequestRepository bookingRequestRepository;
  @Autowired private ProviderDispatchService providerDispatchService;

  @BindService @Autowired private ProviderRequestHandler providerRequestHandler;
  @BindService @Autowired private BookingConfirmationSaga bookingConfirmationSaga;
  @BindService @Autowired private CancellationHandler cancellationHandler;

  @Test
  void acceptConfirmPartialConfirmAndCancelViaRestate(@RestateClient Client client) {
    String tripId = UUID.randomUUID().toString();
    String bookingId = UUID.randomUUID().toString();
    tripRepository.save(
        Trip.builder()
            .id(tripId)
            .userId("e2e-traveller-id")
            .title("Coorg loop")
            .destinationRegion("Coorg")
            .days(3)
            .budgetTier("standard")
            .travelStyle("mixed")
            .groupSize(2)
            .status("PLAN_SELECTED")
            .build());
    bookingRepository.save(
        Booking.builder().id(bookingId).tripId(tripId).userId("e2e-traveller-id").status("DRAFT").build());

    providerDispatchService.dispatchBooking(bookingId);
    bookingRepository.findById(bookingId).ifPresent(b -> {
      b.setStatus("DISPATCHING");
      bookingRepository.save(b);
    });

    List<BookingRequest> requests = bookingRequestRepository.findByBookingId(bookingId);
    assertThat(requests).hasSizeGreaterThanOrEqualTo(2);

    for (BookingRequest request : requests) {
      ProviderRequestHandlerClient.fromClient(client, request.getId()).accept();
      assertThat(bookingRequestRepository.findById(request.getId()))
          .isPresent()
          .get()
          .extracting(BookingRequest::getStatus)
          .isEqualTo("ACCEPTED");
    }

    BookingConfirmationSagaClient.fromClient(client).partialConfirm(bookingId);
    assertThat(bookingRepository.findById(bookingId))
        .isPresent()
        .get()
        .extracting(Booking::getStatus)
        .isEqualTo("PARTIALLY_CONFIRMED");

    BookingConfirmationSagaClient.fromClient(client).confirm(bookingId);
    assertThat(bookingRepository.findById(bookingId))
        .isPresent()
        .get()
        .extracting(Booking::getStatus)
        .isEqualTo("CONFIRMED");

    CancellationHandlerClient.fromClient(client).processCancellation(bookingId);
    assertThat(bookingRepository.findById(bookingId))
        .isPresent()
        .get()
        .extracting(Booking::getStatus)
        .isEqualTo("CANCELLED");
  }
}
