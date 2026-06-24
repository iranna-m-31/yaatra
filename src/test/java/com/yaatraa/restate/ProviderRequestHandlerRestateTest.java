package com.yaatraa.restate;

import static org.assertj.core.api.Assertions.assertThat;

import com.yaatraa.model.BookingRequest;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.support.PostgresIntegrationTest;
import dev.restate.client.Client;
import dev.restate.sdk.testing.BindService;
import dev.restate.sdk.testing.RestateClient;
import dev.restate.sdk.testing.RestateTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@RestateTest
class ProviderRequestHandlerRestateTest extends PostgresIntegrationTest {

  @Autowired private BookingRequestRepository bookingRequestRepository;

  @BindService @Autowired private ProviderRequestHandler providerRequestHandler;

  @Test
  void acceptUpdatesBookingRequestStatus(@RestateClient Client client) {
    String requestId = UUID.randomUUID().toString();
    bookingRequestRepository.save(
        BookingRequest.builder()
            .id(requestId)
            .bookingId("booking-test-1")
            .providerId("prov-coorg-stay-01")
            .category("STAY")
            .status("PENDING")
            .build());

    ProviderRequestHandlerClient.fromClient(client, requestId).accept();

    assertThat(bookingRequestRepository.findById(requestId))
        .isPresent()
        .get()
        .extracting(BookingRequest::getStatus)
        .isEqualTo("ACCEPTED");
  }
}
