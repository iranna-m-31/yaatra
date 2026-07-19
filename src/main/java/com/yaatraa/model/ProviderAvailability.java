package com.yaatraa.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderAvailability {
  private String id;
  private String providerId;
  private LocalDate date;
  private LocalTime startTime;
  private LocalTime endTime;
  private boolean available;
  private String recurrenceRule;
  private OffsetDateTime createdAt;
  private OffsetDateTime updatedAt;
}