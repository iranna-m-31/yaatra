package com.yaatraa.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cancellation {
  private String id;
  private String bookingId;
  private String reason;
  private String refundPolicy;
  private String status;
  private Instant cancelledAt;
}
