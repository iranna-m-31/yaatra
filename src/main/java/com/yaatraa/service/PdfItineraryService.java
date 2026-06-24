package com.yaatraa.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.yaatraa.model.Booking;
import com.yaatraa.model.Itinerary;
import com.yaatraa.model.Trip;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PdfItineraryService {

  private final Path outputDir;

  public PdfItineraryService(
      @Value("${yaatraa.pdf.output-dir:build/itinerary-pdf}") String outputDir) {
    this.outputDir = Path.of(outputDir);
  }

  public String generateAndStore(Trip trip, Itinerary itinerary, Booking booking) {
    try {
      Files.createDirectories(outputDir);
      String html =
          """
          <html><body>
          <h1>Yaatraa Itinerary</h1>
          <h2>%s</h2>
          <p>Trip: %s</p>
          <p>Variant: %s</p>
          <p>%s</p>
          <p>Total per person: %s</p>
          <p>Group total: %s</p>
          </body></html>
          """
              .formatted(
                  trip.getTitle(),
                  trip.getDestinationRegion(),
                  itinerary.getVariantName(),
                  itinerary.getSummary(),
                  itinerary.getTotalCostPerPerson(),
                  itinerary.getTotalCostGroup());
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      PdfRendererBuilder builder = new PdfRendererBuilder();
      builder.withHtmlContent(html, null);
      builder.toStream(out);
      builder.run();
      String fileName = booking.getId() + "-" + UUID.randomUUID() + ".pdf";
      Path target = outputDir.resolve(fileName);
      Files.write(target, out.toByteArray());
      return "/api/bookings/" + booking.getId() + "/itinerary.pdf";
    } catch (Exception e) {
      return null;
    }
  }
}
