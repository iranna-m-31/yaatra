package com.yaatraa.repo;

import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.Cancellation;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Place;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.Trip;
import com.yaatraa.model.User;
import com.yaatraa.model.Waypoint;
import generated.jooq.tables.records.BookingRequestsRecord;
import generated.jooq.tables.records.BookingsRecord;
import generated.jooq.tables.records.CancellationsRecord;
import generated.jooq.tables.records.ItinerariesRecord;
import generated.jooq.tables.records.PlacesRecord;
import generated.jooq.tables.records.ServiceProvidersRecord;
import generated.jooq.tables.records.TripsRecord;
import generated.jooq.tables.records.UsersRecord;
import generated.jooq.tables.records.WaypointsRecord;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

final class RecordMappers {

  private RecordMappers() {}

  static User toUser(UsersRecord record) {
    return User.builder()
        .id(record.getId())
        .email(record.getEmail())
        .passwordHash(record.getPasswordHash())
        .role(record.getRole())
        .displayName(record.getDisplayName())
        .emailVerified(Boolean.TRUE.equals(record.getEmailVerified()))
        .createdAt(toInstant(record.getCreatedAt()))
        .build();
  }

  static Trip toTrip(TripsRecord record) {
    return Trip.builder()
        .id(record.getId())
        .userId(record.getUserId())
        .title(record.getTitle())
        .status(record.getStatus())
        .startPoint(record.getStartPoint())
        .destinationRegion(record.getDestinationRegion())
        .days(record.getDays())
        .budgetTier(record.getBudgetTier())
        .travelStyle(record.getTravelStyle())
        .groupSize(record.getGroupSize())
        .selectedPlanId(record.getSelectedPlanId())
        .createdAt(toInstant(record.getCreatedAt()))
        .build();
  }

  static Place toPlace(PlacesRecord record) {
    return Place.builder()
        .id(record.getId())
        .name(record.getName())
        .category(record.getCategory())
        .region(record.getRegion())
        .latitude(record.getLatitude())
        .longitude(record.getLongitude())
        .entryFee(record.getEntryFee())
        .popularityScore(record.getPopularityScore())
        .description(record.getDescription())
        .ticketRequired(record.getTicketRequired())
        .ticketAuthority(record.getTicketAuthority())
        .ticketBookingUrl(record.getTicketBookingUrl())
        .ticketAvailability(record.getTicketAvailability())
        .build();
  }

  static Waypoint toWaypoint(WaypointsRecord record) {
    return Waypoint.builder()
        .id(record.getId())
        .tripId(record.getTripId())
        .placeId(record.getPlaceId())
        .sequenceOrder(record.getSequenceOrder())
        .latitude(record.getLatitude())
        .longitude(record.getLongitude())
        .build();
  }

  static Itinerary toItinerary(ItinerariesRecord record) {
    return Itinerary.builder()
        .id(record.getId())
        .tripId(record.getTripId())
        .variantName(record.getVariantName())
        .summary(record.getSummary())
        .totalCostPerPerson(record.getTotalCostPerPerson())
        .totalCostGroup(record.getTotalCostGroup())
        .dayScheduleJson(record.getDayScheduleJson())
        .costBreakdownJson(record.getCostBreakdownJson())
        .selected(Boolean.TRUE.equals(record.getSelected()))
        .build();
  }

  static Booking toBooking(BookingsRecord record) {
    return Booking.builder()
        .id(record.getId())
        .tripId(record.getTripId())
        .userId(record.getUserId())
        .status(record.getStatus())
        .travelStartDate(toInstant(record.getTravelStartDate()))
        .confirmedAt(toInstant(record.getConfirmedAt()))
        .itineraryPdfUrl(record.getItineraryPdfUrl())
        .build();
  }

  static BookingRequest toBookingRequest(BookingRequestsRecord record) {
    return BookingRequest.builder()
        .id(record.getId())
        .bookingId(record.getBookingId())
        .providerId(record.getProviderId())
        .category(record.getCategory())
        .status(record.getStatus())
        .offeredPrice(record.getOfferedPrice())
        .slaDeadline(toInstant(record.getSlaDeadline()))
        .respondedAt(toInstant(record.getRespondedAt()))
        .build();
  }

  static ServiceProvider toServiceProvider(ServiceProvidersRecord record) {
    return ServiceProvider.builder()
        .id(record.getId())
        .userId(record.getUserId())
        .businessName(record.getBusinessName())
        .category(record.getCategory())
        .region(record.getRegion())
        .latitude(record.getLatitude())
        .longitude(record.getLongitude())
        .serviceRadiusKm(record.getServiceRadiusKm())
        .kycStatus(record.getKycStatus())
        .basePrice(record.getBasePrice())
        .capacity(record.getCapacity())
        .active(Boolean.TRUE.equals(record.getActive()))
        .build();
  }

  static Cancellation toCancellation(CancellationsRecord record) {
    return Cancellation.builder()
        .id(record.getId())
        .bookingId(record.getBookingId())
        .reason(record.getReason())
        .refundPolicy(record.getRefundPolicy())
        .status(record.getStatus())
        .cancelledAt(toInstant(record.getCancelledAt()))
        .build();
  }

  static Instant toInstant(OffsetDateTime value) {
    return value != null ? value.toInstant() : null;
  }

  static OffsetDateTime toOffsetDateTime(Instant value) {
    return value != null ? OffsetDateTime.ofInstant(value, ZoneOffset.UTC) : null;
  }
}
