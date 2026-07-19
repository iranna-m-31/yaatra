package com.yaatraa.service;

import com.yaatraa.api.ProviderAnalyticsService;
import com.yaatraa.model.BookingRequest;
import com.yaatraa.model.ProviderAnalytics;
import com.yaatraa.repo.BookingRequestRepository;
import com.yaatraa.repo.ServiceProviderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ProviderAnalyticsServiceImpl implements ProviderAnalyticsService {

    private final BookingRequestRepository bookingRequestRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    public ProviderAnalyticsServiceImpl(BookingRequestRepository bookingRequestRepository,
                                        ServiceProviderRepository serviceProviderRepository) {
        this.bookingRequestRepository = bookingRequestRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    @Override
    public ProviderAnalytics getAnalytics(String providerId, LocalDate startDate, LocalDate endDate) {
        List<BookingRequest> requests = bookingRequestRepository.findByProviderIdAndDateRange(providerId, startDate, endDate);

        long totalRequests = requests.size();
        long acceptedRequests = requests.stream().filter(r -> "ACCEPTED".equals(r.getStatus())).count();
        long declinedRequests = requests.stream().filter(r -> "DECLINED".equals(r.getStatus())).count();

        BigDecimal totalRevenue = requests.stream()
            .filter(r -> "ACCEPTED".equals(r.getStatus()))
            .map(BookingRequest::getOfferedPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Double acceptanceRate = totalRequests > 0 ? (double) acceptedRequests / totalRequests * 100 : 0.0;

        // Daily metrics
        Map<LocalDate, List<BookingRequest>> byDate = requests.stream()
            .collect(Collectors.groupingBy(r -> r.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate()));

        List<ProviderAnalytics.DailyMetric> dailyMetrics = new ArrayList<>();
        for (Map.Entry<LocalDate, List<BookingRequest>> entry : byDate.entrySet()) {
            List<BookingRequest> dayRequests = entry.getValue();
            long dayTotal = dayRequests.size();
            long dayAccepted = dayRequests.stream().filter(r -> "ACCEPTED".equals(r.getStatus())).count();
            BigDecimal dayRevenue = dayRequests.stream()
                .filter(r -> "ACCEPTED".equals(r.getStatus()))
                .map(BookingRequest::getOfferedPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            dailyMetrics.add(ProviderAnalytics.DailyMetric.builder()
                .date(entry.getKey())
                .requestsReceived((int) dayTotal)
                .requestsAccepted((int) dayAccepted)
                .revenue(dayRevenue)
                .build());
        }

        // Revenue by category
        Map<String, List<BookingRequest>> byCategory = requests.stream()
            .filter(r -> "ACCEPTED".equals(r.getStatus()))
            .collect(Collectors.groupingBy(BookingRequest::getCategory));

        List<ProviderAnalytics.CategoryRevenue> revenueByCategory = byCategory.entrySet().stream()
            .map(e -> ProviderAnalytics.CategoryRevenue.builder()
                .category(e.getKey())
                .revenue(e.getValue().stream().map(BookingRequest::getOfferedPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                .bookings(e.getValue().size())
                .build())
            .collect(Collectors.toList());

        return ProviderAnalytics.builder()
            .providerId(providerId)
            .periodStart(startDate)
            .periodEnd(endDate)
            .totalRequests((int) totalRequests)
            .acceptedRequests((int) acceptedRequests)
            .cancelledRequests((int) declinedRequests)
            .totalRevenue(totalRevenue)
            .acceptanceRate(acceptanceRate)
            .dailyMetrics(dailyMetrics)
            .revenueByCategory(revenueByCategory)
            .build();
    }

    @Override
    public List<ProviderAnalytics> getAllProvidersAnalytics(LocalDate startDate, LocalDate endDate) {
        return serviceProviderRepository.findAllApproved().stream()
            .map(p -> getAnalytics(p.getId(), startDate, endDate))
            .collect(Collectors.toList());
    }
}