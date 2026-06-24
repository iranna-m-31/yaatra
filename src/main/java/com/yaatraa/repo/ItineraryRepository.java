package com.yaatraa.repo;

import static generated.jooq.tables.Itineraries.ITINERARIES;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Itinerary;
import generated.jooq.tables.records.ItinerariesRecord;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class ItineraryRepository {

  private final DSLContext dsl;

  public ItineraryRepository(DSLContext dsl) {
    this.dsl = dsl;
  }

  public Optional<Itinerary> findById(String id) {
    return dsl.selectFrom(ITINERARIES)
        .where(ITINERARIES.ID.eq(id))
        .fetchOptional(RecordMappers::toItinerary);
  }

  public List<Itinerary> findByTripId(String tripId) {
    return dsl.selectFrom(ITINERARIES)
        .where(ITINERARIES.TRIP_ID.eq(tripId))
        .fetch(RecordMappers::toItinerary);
  }

  public List<Itinerary> findAll(Pagination pagination) {
    return dsl.selectFrom(ITINERARIES)
        .limit(JooqSupport.limit(pagination))
        .offset(JooqSupport.offset(pagination))
        .fetch(RecordMappers::toItinerary);
  }

  public Itinerary save(Itinerary itinerary) {
    if (findById(itinerary.getId()).isPresent()) {
      dsl.update(ITINERARIES)
          .set(ITINERARIES.TRIP_ID, itinerary.getTripId())
          .set(ITINERARIES.VARIANT_NAME, itinerary.getVariantName())
          .set(ITINERARIES.SUMMARY, itinerary.getSummary())
          .set(
              ITINERARIES.TOTAL_COST_PER_PERSON,
              itinerary.getTotalCostPerPerson() != null
                  ? itinerary.getTotalCostPerPerson()
                  : BigDecimal.ZERO)
          .set(
              ITINERARIES.TOTAL_COST_GROUP,
              itinerary.getTotalCostGroup() != null ? itinerary.getTotalCostGroup() : BigDecimal.ZERO)
          .set(ITINERARIES.DAY_SCHEDULE_JSON, itinerary.getDayScheduleJson())
          .set(ITINERARIES.COST_BREAKDOWN_JSON, itinerary.getCostBreakdownJson())
          .set(ITINERARIES.SELECTED, itinerary.isSelected())
          .where(ITINERARIES.ID.eq(itinerary.getId()))
          .execute();
    } else {
      ItinerariesRecord record = dsl.newRecord(ITINERARIES);
      record.setId(itinerary.getId());
      record.setTripId(itinerary.getTripId());
      record.setVariantName(itinerary.getVariantName());
      record.setSummary(itinerary.getSummary());
      record.setTotalCostPerPerson(
          itinerary.getTotalCostPerPerson() != null
              ? itinerary.getTotalCostPerPerson()
              : BigDecimal.ZERO);
      record.setTotalCostGroup(
          itinerary.getTotalCostGroup() != null ? itinerary.getTotalCostGroup() : BigDecimal.ZERO);
      record.setDayScheduleJson(itinerary.getDayScheduleJson());
      record.setCostBreakdownJson(itinerary.getCostBreakdownJson());
      record.setSelected(itinerary.isSelected());
      record.insert();
    }
    return itinerary;
  }

  public void clearSelectedForTrip(String tripId) {
    dsl.update(ITINERARIES).set(ITINERARIES.SELECTED, false).where(ITINERARIES.TRIP_ID.eq(tripId)).execute();
  }

  public void deleteByTripId(String tripId) {
    dsl.deleteFrom(ITINERARIES).where(ITINERARIES.TRIP_ID.eq(tripId)).execute();
  }
}
