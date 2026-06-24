package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.CancellationService;
import com.yaatraa.model.Cancellation;
import com.yaatraa.restate.CancellationHandlerClient;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.CancellationRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("cancellationService")
public class CancellationServiceImpl implements CancellationService {

  private final CancellationRepository cancellationRepository;
  private final BookingRepository bookingRepository;
  private final ObjectProvider<CancellationHandlerClient.IngressClient> cancellationClient;

  public CancellationServiceImpl(
      CancellationRepository cancellationRepository,
      BookingRepository bookingRepository,
      ObjectProvider<CancellationHandlerClient.IngressClient> cancellationClient) {
    this.cancellationRepository = cancellationRepository;
    this.bookingRepository = bookingRepository;
    this.cancellationClient = cancellationClient;
  }

  @Override
  public JsonApiResponseEntity<Cancellation> findAll(
      JsonApiServiceContext context, Cancellation entity) {
    List<Cancellation> cancellations = cancellationRepository.findAll(context.getPagination());
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount((long) cancellations.size());
    return JsonApiResponseEntity.ofMany(cancellations, meta);
  }

  @Override
  public JsonApiResponseEntity<Cancellation> findById(
      JsonApiServiceContext context, Cancellation entity) {
    Cancellation cancellation =
        cancellationRepository
            .findById(context.getPathVariable("id"))
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cancellation not found"));
    return JsonApiResponseEntity.of(cancellation);
  }

  @Override
  public JsonApiResponseEntity<Cancellation> create(
      JsonApiServiceContext context, Cancellation entity) {
    bookingRepository
        .findById(entity.getBookingId())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    Cancellation cancellation =
        Cancellation.builder()
            .id(UUID.randomUUID().toString())
            .bookingId(entity.getBookingId())
            .reason(entity.getReason())
            .refundPolicy(entity.getRefundPolicy() != null ? entity.getRefundPolicy() : "PAY_AT_PROPERTY_NO_REFUND")
            .status("PENDING")
            .cancelledAt(Instant.now())
            .build();
    cancellationRepository.save(cancellation);
    cancellationClient.ifAvailable(
        client -> client.send().processCancellation(cancellation.getId()));
    return JsonApiResponseEntity.created(cancellation);
  }
}
