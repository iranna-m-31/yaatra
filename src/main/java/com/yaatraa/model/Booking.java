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
public class Booking {
  private String id;
  private String tripId;
  private String userId;
  private String status;
  private Instant travelStartDate;
  private Instant confirmedAt;
  private String itineraryPdfUrl;
}
