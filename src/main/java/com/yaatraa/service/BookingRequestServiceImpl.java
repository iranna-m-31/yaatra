package com.yaatraa.service;

import com.jsonapi.openapi.context.JsonApiServiceContext;
import com.jsonapi.openapi.model.JsonApiDocumentMeta;
import com.jsonapi.openapi.model.JsonApiResponseEntity;
import com.yaatraa.api.BookingRequestService;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service("bookingRequestService")
public class BookingRequestServiceImpl implements BookingRequestService {

  private static final Pattern BOOKING_ID_FILTER =
      Pattern.compile("\"field\"\\s*:\\s*\"bookingId\".*\"value\"\\s*:\\s*\"([^\"]+)\"");

  private final BookingRequestRepository bookingRequestRepository;
  private final ServiceProviderRepository serviceProviderRepository;
  private final BookingRepository bookingRepository;

  public BookingRequestServiceImpl(
      BookingRequestRepository bookingRequestRepository,
      ServiceProviderRepository serviceProviderRepository,
      BookingRepository bookingRepository) {
    this.bookingRequestRepository = bookingRequestRepository;
    this.serviceProviderRepository = serviceProviderRepository;
    this.bookingRepository = bookingRepository;
  }

  @Override
  public JsonApiResponseEntity<BookingRequest> findAll(
      JsonApiServiceContext context, BookingRequest entity) {
    UserPrincipal principal = currentUser();
    List<BookingRequest> requests;
    if (principal != null && principal.getRole() == Role.PROVIDER) {
      requests = bookingRequestRepository.findByProviderUserId(principal.getId(), context.getPagination());
    } else if (principal != null && principal.getRole() == Role.TRAVELLER) {
      String bookingId = readBookingIdFilter(context);
      if (bookingId == null) {
        requests = List.of();
      } else {
        requests =
            bookingRepository
                .findById(bookingId)
                .filter(booking -> principal.getId().equals(booking.getUserId()))
                .map(booking -> bookingRequestRepository.findByBookingId(bookingId))
                .orElse(List.of());
      }
    } else if (principal != null && principal.getRole() == Role.ADMIN) {
      requests = bookingRequestRepository.findAll(context.getPagination());
    } else {
      requests = List.of();
    }
    JsonApiDocumentMeta meta = new JsonApiDocumentMeta();
    meta.setTotalCount((long) requests.size());
    return JsonApiResponseEntity.ofMany(requests, meta);
  }

  @Override
  public JsonApiResponseEntity<BookingRequest> findById(
      JsonApiServiceContext context, BookingRequest entity) {
    BookingRequest request = loadAuthorizedRequest(context.getPathVariable("id"));
    return JsonApiResponseEntity.of(request);
  }

  @Override
  public JsonApiResponseEntity<BookingRequest> accept(
      JsonApiServiceContext context, BookingRequest entity) {
    return updateStatus(context, "ACCEPTED");
  }

  @Override
  public JsonApiResponseEntity<BookingRequest> decline(
      JsonApiServiceContext context, BookingRequest entity) {
    return updateStatus(context, "DECLINED");
  }

  @Override
  public JsonApiResponseEntity<BookingRequest> counter(
      JsonApiServiceContext context, BookingRequest entity) {
    BookingRequest request = loadAuthorizedRequest(context.getPathVariable("id"));
    request.setStatus("COUNTERED");
    if (entity != null && entity.getOfferedPrice() != null) {
      request.setOfferedPrice(entity.getOfferedPrice());
    }
    request.setRespondedAt(Instant.now());
    return JsonApiResponseEntity.of(bookingRequestRepository.save(request));
  }

  private JsonApiResponseEntity<BookingRequest> updateStatus(
      JsonApiServiceContext context, String status) {
    BookingRequest request = loadAuthorizedRequest(context.getPathVariable("id"));
    request.setStatus(status);
    request.setRespondedAt(Instant.now());
    return JsonApiResponseEntity.of(bookingRequestRepository.save(request));
  }

  private BookingRequest loadAuthorizedRequest(String requestId) {
    BookingRequest request =
        bookingRequestRepository
            .findById(requestId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking request not found"));
    UserPrincipal principal = currentUser();
    if (principal == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
    }
    if (principal.getRole() == Role.ADMIN) {
      return request;
    }
    if (principal.getRole() != Role.PROVIDER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Provider access required");
    }
    ServiceProvider provider =
        serviceProviderRepository
            .findByUserId(principal.getId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.FORBIDDEN, "No provider profile linked"));
    if (!provider.getId().equals(request.getProviderId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Request not assigned to this provider");
    }
    return request;
  }

  private UserPrincipal currentUser() {
    if (SecurityContextHolder.getContext().getAuthentication() != null
        && SecurityContextHolder.getContext().getAuthentication().getPrincipal()
            instanceof UserPrincipal principal) {
      return principal;
    }
    return null;
  }

  private String readBookingIdFilter(JsonApiServiceContext context) {
    String filter = context.getFilter();
    if (filter == null || filter.isBlank()) {
      return null;
    }
    Matcher matcher = BOOKING_ID_FILTER.matcher(filter);
    return matcher.find() ? matcher.group(1) : null;
  }
}
