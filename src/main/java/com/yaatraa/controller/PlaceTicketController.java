package com.yaatraa.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/places")
public class PlaceTicketController {

  private final DSLContext dsl;

  public PlaceTicketController(DSLContext dsl) {
    this.dsl = dsl;
  }

  @GetMapping("/ticket-alerts")
  public ResponseEntity<Map<String, Object>> ticketAlerts(@RequestParam String region) {
    List<Map<String, Object>> alerts =
        dsl.select(
                DSL.field("id", String.class),
                DSL.field("name", String.class),
                DSL.field("ticket_required", Boolean.class),
                DSL.field("ticket_authority", String.class),
                DSL.field("ticket_booking_url", String.class),
                DSL.field("ticket_availability", String.class))
            .from(DSL.table("places"))
            .where(DSL.field("region", String.class).eq(region))
            .and(
                DSL.field("ticket_required", Boolean.class)
                    .eq(true)
                    .or(DSL.field("ticket_availability", String.class).eq("SOLD_OUT")))
            .fetch(
                record -> {
                  Map<String, Object> m = new LinkedHashMap<>();
                  m.put("id", record.get("id", String.class));
                  m.put("name", record.get("name", String.class));
                  m.put("ticketRequired", Boolean.TRUE.equals(record.get("ticket_required", Boolean.class)));
                  m.put("ticketAuthority", record.get("ticket_authority", String.class));
                  m.put("ticketBookingUrl", record.get("ticket_booking_url", String.class));
                  m.put("ticketAvailability", record.get("ticket_availability", String.class));
                  return m;
                });
    return ResponseEntity.ok(Map.of("region", region, "alerts", alerts));
  }
}
