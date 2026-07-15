package ie.sruth.analytics.dashboard.presentation.rest;

import ie.sruth.analytics.dashboard.application.DashboardQueryService;
import ie.sruth.analytics.dashboard.application.dto.AlertDto;
import ie.sruth.analytics.dashboard.application.dto.AnalyticsDto;
import ie.sruth.analytics.dashboard.application.dto.CurrentStatusDto;
import ie.sruth.analytics.dashboard.application.dto.ReadingDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public final class DashboardController {

    private final DashboardQueryService queryService;

    public DashboardController(final DashboardQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/status/current")
    public CurrentStatusDto getCurrentStatus() {
        return queryService.getCurrentStatus();
    }

    @GetMapping("/readings/recent")
    public List<ReadingDto> getRecentReadings(
            @RequestParam(defaultValue = "24") final int hours) {
        return queryService.getRecentReadings(hours);
    }

    @GetMapping("/analytics/summary")
    public ResponseEntity<AnalyticsDto> getAnalyticsSummary() {
        final AnalyticsDto summary = queryService.getAnalyticsSummary();
        if (summary == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/alerts/active")
    public List<AlertDto> getActiveAlerts() {
        return queryService.getActiveAlerts();
    }

    @GetMapping("/fuel-mix/latest")
    public Map<String, BigDecimal> getLatestFuelMix() {
        return queryService.getLatestFuelMix();
    }
}
