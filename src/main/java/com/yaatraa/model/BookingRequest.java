package com.yaatraa.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
  private String id;
  private String bookingId;
  private String providerId;
  private String category;
  private String status;
  private BigDecimal offeredPrice;
  private Instant slaDeadline;
  private Instant respondedAt;
  private Instant createdAt;
}
