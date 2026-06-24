package com.yaatraa.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Itinerary {
  private String id;
  private String tripId;
  private String variantName;
  private String summary;
  private BigDecimal totalCostPerPerson;
  private BigDecimal totalCostGroup;
  private String dayScheduleJson;
  private String costBreakdownJson;
  private boolean selected;
}
