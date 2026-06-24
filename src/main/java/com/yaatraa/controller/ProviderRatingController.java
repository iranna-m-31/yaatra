package com.yaatraa.controller;

import com.yaatraa.model.Booking;
import com.yaatraa.repo.BookingRepository;
import com.yaatraa.repo.ProviderRatingRepository;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/providers")
public class ProviderRatingController {

  private final ProviderRatingRepository providerRatingRepository;
  private final BookingRepository bookingRepository;

  public ProviderRatingController(
      ProviderRatingRepository providerRatingRepository, BookingRepository bookingRepository) {
    this.providerRatingRepository = providerRatingRepository;
    this.bookingRepository = bookingRepository;
  }

  @GetMapping("/{id}/ratings")
  public ResponseEntity<Map<String, Object>> ratings(@PathVariable String id) {
    double avg = providerRatingRepository.averageScore(id);
    long count = providerRatingRepository.countByProvider(id);
    return ResponseEntity.ok(Map.of("providerId", id, "averageScore", avg, "count", count));
  }

  @PostMapping("/{id}/ratings")
  public ResponseEntity<Map<String, Object>> rate(
      @PathVariable String id,
      @RequestBody Map<String, Object> body,
      @AuthenticationPrincipal UserPrincipal principal) {
    if (principal == null || principal.getRole() != Role.TRAVELLER) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Traveller access required");
    }
    int score = ((Number) body.getOrDefault("score", 5)).intValue();
    if (score < 1 || score > 5) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Score must be 1-5");
    }
    String bookingId = (String) body.get("bookingId");
    if (bookingId != null) {
      Booking booking =
          bookingRepository
              .findById(bookingId)
              .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
      if (!principal.getId().equals(booking.getUserId())) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your booking");
      }
    }
    String ratingId = UUID.randomUUID().toString();
    providerRatingRepository.save(
        ratingId, id, principal.getId(), bookingId, score, (String) body.get("comment"), Instant.now());
    return ResponseEntity.ok(Map.of("id", ratingId, "score", score));
  }
}
