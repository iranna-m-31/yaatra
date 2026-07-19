package com.yaatraa.repo;

import com.yaatraa.model.AdminFeatureFlag;
import com.yaatraa.model.Booking;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.Cancellation;
import com.yaatraa.model.CohortRetention;
import com.yaatraa.model.Dispute;
import com.yaatraa.model.DisputeEvidence;
import com.yaatraa.model.DisputeMessage;
import com.yaatraa.model.FunnelMetricsDaily;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.LoyaltyTransaction;
import com.yaatraa.model.LoyaltyWallet;
import com.yaatraa.model.LtvMetrics;
import com.yaatraa.model.Place;
import com.yaatraa.model.ProviderAnalytics;
import com.yaatraa.model.ProviderAvailability;
import com.yaatraa.model.ProviderMessage;
import com.yaatraa.model.Referral;
import com.yaatraa.model.SeoPage;
import com.yaatraa.model.ServiceProvider;
import com.yaatraa.model.SitemapUrl;
import com.yaatraa.model.Trip;
import com.yaatraa.model.User;
import com.yaatraa.model.Waypoint;
import generated.jooq.tables.records.AdminFeatureFlagsRecord;
import generated.jooq.tables.records.BookingRequestsRecord;
import generated.jooq.tables.records.BookingsRecord;
import generated.jooq.tables.records.CancellationsRecord;
import generated.jooq.tables.records.CohortRetentionRecord;
import generated.jooq.tables.records.DisputeEvidenceRecord;
import generated.jooq.tables.records.DisputeMessagesRecord;
import generated.jooq.tables.records.DisputesRecord;
import generated.jooq.tables.records.FunnelMetricsDailyRecord;
import generated.jooq.tables.records.ItinerariesRecord;
import generated.jooq.tables.records.LoyaltyTransactionsRecord;
import generated.jooq.tables.records.LoyaltyWalletsRecord;
import generated.jooq.tables.records.LtvMetricsRecord;
import generated.jooq.tables.records.PlacesRecord;
import generated.jooq.tables.records.ProviderAnalyticsRecord;
import generated.jooq.tables.records.ProviderAvailabilityRecord;
import generated.jooq.tables.records.ProviderMessagesRecord;
import generated.jooq.tables.records.ReferralsRecord;
import generated.jooq.tables.records.SeoPagesRecord;
import generated.jooq.tables.records.ServiceProvidersRecord;
import generated.jooq.tables.records.SitemapUrlsRecord;
import generated.jooq.tables.records.TripsRecord;
import generated.jooq.tables.records.UsersRecord;
import generated.jooq.tables.records.WaypointsRecord;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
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
        .createdAt(toInstant(record.getCreatedAt()))
        .build();
  }

  static ServiceProvider toServiceProvider(ServiceProvidersRecord record) {
    return ServiceProvider.builder()
        .id(record.getId())
        .userId(record.getUserId())
        .businessName(record.getBusinessName())
        .region(record.getRegion())
        .latitude(record.getLatitude())
        .longitude(record.getLongitude())
        .serviceRadiusKm(record.getServiceRadiusKm())
        .kycStatus(record.getKycStatus())
        .basePrice(record.getBasePrice())
        .capacity(record.getCapacity())
        .active(Boolean.TRUE.equals(record.getActive()))
        .onboardingStep(record.getOnboardingStep() != null ? record.getOnboardingStep() : 0)
        .build();
  }

  static ProviderAvailability toProviderAvailability(ProviderAvailabilityRecord record) {
    return ProviderAvailability.builder()
        .id(record.getId())
        .providerId(record.getProviderId())
        .date(record.getDate())
        .startTime(record.getStartTime())
        .endTime(record.getEndTime())
        .available(Boolean.TRUE.equals(record.getIsAvailable()))
        .recurrenceRule(record.getRecurrenceRule())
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

  static ProviderAnalytics toProviderAnalytics(
      generated.jooq.tables.records.ProviderAnalyticsRecord record) {
    return ProviderAnalytics.builder()
        .providerId(record.getProviderId())
        .businessName("")
        .periodStart(record.getDate())
        .periodEnd(record.getDate())
        .totalRequests(record.getTotalBookings())
        .acceptedRequests(record.getCompletedBookings())
        .cancelledRequests(record.getCancelledBookings())
        .totalRevenue(record.getTotalRevenue())
        .avgResponseTimeMinutes(record.getAvgResponseTimeMinutes())
        .avgRating(record.getAvgRating() != null ? record.getAvgRating().doubleValue() : null)
        .build();
  }

  static ProviderMessage toProviderMessage(
      generated.jooq.tables.records.ProviderMessagesRecord record) {
    return ProviderMessage.builder()
        .id(record.getId())
        .bookingId(record.getBookingId())
        .senderId(record.getSenderId())
        .senderRole(record.getSenderRole())
        .recipientId(record.getRecipientId())
        .recipientRole(record.getRecipientRole())
        .content(record.getContent())
        .timestamp(record.getTimestamp() != null ? record.getTimestamp().toInstant() : null)
        .read(Boolean.TRUE.equals(record.getRead()))
        .build();
  }

  static com.yaatraa.model.FunnelMetricsDaily toFunnelMetricsDaily(
      generated.jooq.tables.records.FunnelMetricsDailyRecord record) {
    return com.yaatraa.model.FunnelMetricsDaily.builder()
        .date(record.getDate())
        .stage(record.getStage())
        .region(record.getRegion())
        .count(record.getCount())
        .build();
  }

  static com.yaatraa.model.CohortRetention toCohortRetention(
      generated.jooq.tables.records.CohortRetentionRecord record) {
    return com.yaatraa.model.CohortRetention.builder()
        .cohortMonth(record.getCohortMonth())
        .periodNumber(record.getPeriodNumber())
        .region(record.getRegion())
        .totalUsers(record.getTotalUsers())
        .activeUsers(record.getActiveUsers())
        .build();
  }

  static com.yaatraa.model.LtvMetrics toLtvMetrics(
      generated.jooq.tables.records.LtvMetricsRecord record) {
    return com.yaatraa.model.LtvMetrics.builder()
        .providerId(record.getProviderId())
        .totalBookings(record.getTotalBookings())
        .completedBookings(record.getCompletedBookings())
        .totalRevenue(record.getTotalRevenue())
        .avgBookingValue(record.getAvgBookingValue())
        .avgRating(record.getAvgRating())
        .lifetimeDays(record.getLifetimeDays())
        .lastBookingDate(record.getLastBookingDate())
        .build();
  }

  static com.yaatraa.model.AdminFeatureFlag toAdminFeatureFlag(
      generated.jooq.tables.records.AdminFeatureFlagsRecord record) {
    return com.yaatraa.model.AdminFeatureFlag.builder()
        .id(record.getId())
        .flagKey(record.getFlagKey())
        .description(record.getDescription())
        .enabled(Boolean.TRUE.equals(record.getEnabled()))
        .rolloutPercentage(record.getRolloutPercentage())
        .targetRoles(record.getTargetRoles())
        .targetRegions(record.getTargetRegions())
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .updatedAt(record.getUpdatedAt() != null ? record.getUpdatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.Dispute toDispute(
      generated.jooq.tables.records.DisputesRecord record) {
    return com.yaatraa.model.Dispute.builder()
        .id(record.getId())
        .bookingId(record.getBookingId())
        .initiatedBy(record.getInitiatedBy())
        .initiatedByRole(record.getInitiatedByRole())
        .reason(record.getReason())
        .description(record.getDescription())
        .status(record.getStatus())
        .mediatorId(record.getMediatorId())
        .resolution(record.getResolution())
        .ruling(record.getRuling())
        .refundAmount(record.getRefundAmount())
        .slaDeadline(record.getSlaDeadline() != null ? record.getSlaDeadline().toInstant() : null)
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .updatedAt(record.getUpdatedAt() != null ? record.getUpdatedAt().toInstant() : null)
        .resolvedAt(record.getResolvedAt() != null ? record.getResolvedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.DisputeEvidence toDisputeEvidence(
      generated.jooq.tables.records.DisputeEvidenceRecord record) {
    return com.yaatraa.model.DisputeEvidence.builder()
        .id(record.getId())
        .disputeId(record.getDisputeId())
        .uploadedBy(record.getUploadedBy())
        .fileUrl(record.getFileUrl())
        .fileType(record.getFileType())
        .description(record.getDescription())
        .uploadedAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.DisputeMessage toDisputeMessage(
      generated.jooq.tables.records.DisputeMessagesRecord record) {
    return com.yaatraa.model.DisputeMessage.builder()
        .id(record.getId())
        .disputeId(record.getDisputeId())
        .senderId(record.getSenderId())
        .senderRole(record.getSenderRole())
        .content(record.getContent())
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.Referral toReferral(
      generated.jooq.tables.records.ReferralsRecord record) {
    return com.yaatraa.model.Referral.builder()
        .id(record.getId())
        .referrerId(record.getReferrerId())
        .refereeId(record.getRefereeId())
        .referralCode(record.getReferralCode())
        .status(record.getStatus())
        .rewardCredits(record.getRewardCredits() != null ? java.math.BigDecimal.valueOf(record.getRewardCredits()) : null)
        .refereeFirstBookingId(record.getRefereeFirstBookingId())
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .completedAt(record.getCompletedAt() != null ? record.getCompletedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.LoyaltyWallet toLoyaltyWallet(
      generated.jooq.tables.records.LoyaltyWalletsRecord record) {
    return com.yaatraa.model.LoyaltyWallet.builder()
        .userId(record.getUserId())
        .creditsBalance(record.getCreditsBalance())
        .tier(record.getTier())
        .lifetimeCreditsEarned(record.getLifetimeCreditsEarned())
        .lifetimeCreditsSpent(record.getLifetimeCreditsSpent())
        .totalBookings(record.getTotalBookings())
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .updatedAt(record.getUpdatedAt() != null ? record.getUpdatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.LoyaltyTransaction toLoyaltyTransaction(
      generated.jooq.tables.records.LoyaltyTransactionsRecord record) {
    return com.yaatraa.model.LoyaltyTransaction.builder()
        .id(record.getId())
        .userId(record.getUserId())
        .type(record.getType())
        .amount(record.getAmount())
        .balanceAfter(record.getBalanceAfter())
        .description(record.getDescription())
        .referenceId(record.getReferenceId())
        .referenceType(record.getReferenceType())
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.SeoPage toSeoPage(
      generated.jooq.tables.records.SeoPagesRecord record) {
    return com.yaatraa.model.SeoPage.builder()
        .id(record.getId())
        .slug(record.getSlug())
        .pageType(record.getPageType())
        .region(record.getRegion())
        .placeId(record.getPlaceId())
        .title(record.getTitle())
        .metaDescription(record.getMetaDescription())
        .metaKeywords(record.getMetaKeywords())
        .ogTitle(record.getOgTitle())
        .ogDescription(record.getOgDescription())
        .ogImage(record.getOgImage())
        .twitterCard(record.getTwitterCard())
        .canonicalUrl(record.getCanonicalUrl())
        .structuredData(record.getStructuredData() != null ? new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(record.getStructuredData()) : null)
        .contentHtml(record.getContentHtml())
        .status(record.getStatus())
        .publishedAt(record.getPublishedAt() != null ? record.getPublishedAt().toInstant() : null)
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .updatedAt(record.getUpdatedAt() != null ? record.getUpdatedAt().toInstant() : null)
        .build();
  }

  static com.yaatraa.model.SitemapUrl toSitemapUrl(
      generated.jooq.tables.records.SitemapUrlsRecord record) {
    return com.yaatraa.model.SitemapUrl.builder()
        .id(record.getId())
        .url(record.getUrl())
        .changeFreq(record.getChangeFreq())
        .priority(record.getPriority())
        .lastModified(record.getLastModified() != null ? record.getLastModified().toInstant() : null)
        .includeInSitemap(Boolean.TRUE.equals(record.getIncludeInSitemap()))
        .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
        .build();
  }

  static Instant toInstant(OffsetDateTime value) {
    return value != null ? value.toInstant() : null;
  }

  static OffsetDateTime toOffsetDateTime(Instant value) {
    return value != null ? OffsetDateTime.ofInstant(value, ZoneOffset.UTC) : null;
  }
}
