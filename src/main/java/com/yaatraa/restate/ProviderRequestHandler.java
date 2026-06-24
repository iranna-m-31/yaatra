package com.yaatraa.restate;

import com.yaatraa.model.BookingRequest;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.service.RestateJobWrapper;
import dev.restate.sdk.ObjectContext;
import dev.restate.sdk.SharedObjectContext;
import dev.restate.sdk.annotation.Handler;
import dev.restate.sdk.annotation.Shared;
import dev.restate.sdk.common.StateKey;
import dev.restate.sdk.springboot.RestateVirtualObject;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RestateVirtualObject
public class ProviderRequestHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(ProviderRequestHandler.class);
  private static final StateKey<String> STATUS = StateKey.of("status", String.class);

  private final BookingRequestRepository bookingRequestRepository;

  public ProviderRequestHandler(BookingRequestRepository bookingRequestRepository) {
    this.bookingRequestRepository = bookingRequestRepository;
  }

  @Handler
  public void processRequest(ObjectContext ctx, String requestId) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          ctx.set(STATUS, "PENDING");
          bookingRequestRepository
              .findById(requestId)
              .ifPresent(
                  request -> {
                    request.setStatus("PENDING");
                    bookingRequestRepository.save(request);
                  });
          LOGGER.info("Provider request {} submitted", requestId);
        });
  }

  @Handler
  public void accept(ObjectContext ctx) {
    updateStatus(ctx, "ACCEPTED");
  }

  @Handler
  public void decline(ObjectContext ctx) {
    updateStatus(ctx, "DECLINED");
  }

  @Shared
  public Map<String, Object> getStatus(SharedObjectContext ctx) {
    Map<String, Object> status = new HashMap<>();
    status.put("requestId", ctx.key());
    status.put("status", ctx.get(STATUS).orElse("UNKNOWN"));
    bookingRequestRepository
        .findById(ctx.key())
        .ifPresent(
            request -> {
              status.put("bookingId", request.getBookingId());
              status.put("providerId", request.getProviderId());
              status.put("respondedAt", request.getRespondedAt());
            });
    return status;
  }

  private void updateStatus(ObjectContext ctx, String status) {
    RestateJobWrapper.runAsSystem(
        ctx,
        () -> {
          ctx.set(STATUS, status);
          BookingRequest request =
              bookingRequestRepository
                  .findById(ctx.key())
                  .orElseThrow(
                      () -> new IllegalStateException("Request not found: " + ctx.key()));
          request.setStatus(status);
          request.setRespondedAt(Instant.now());
          bookingRequestRepository.save(request);
        });
  }
}
