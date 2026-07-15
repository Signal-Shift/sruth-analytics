package ie.sruth.analytics.ingest.application;

import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.ingest.infrastructure.config.IngestProperties;
import ie.sruth.analytics.ingest.infrastructure.eirgrid.EirGridApiClient;
import ie.sruth.analytics.ingest.infrastructure.eirgrid.EirGridDataResponse;
import ie.sruth.analytics.ingest.infrastructure.eirgrid.EirGridResponseMapper;
import ie.sruth.analytics.ingest.infrastructure.eirgrid.EirGridStatsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public final class PollEnergyDataUseCase {

    private static final Logger log = LoggerFactory.getLogger(PollEnergyDataUseCase.class);
    private static final List<String> AREAS = List.of(
            "demandactual", "generationactual", "windactual", "fuelmix"
    );

    private final EirGridApiClient apiClient;
    private final EirGridResponseMapper mapper;
    private final PublishReadingUseCase publishReadingUseCase;
    private final IngestProperties properties;

    public PollEnergyDataUseCase(
            final EirGridApiClient apiClient,
            final EirGridResponseMapper mapper,
            final PublishReadingUseCase publishReadingUseCase,
            final IngestProperties properties) {
        this.apiClient = apiClient;
        this.mapper = mapper;
        this.publishReadingUseCase = publishReadingUseCase;
        this.properties = properties;
    }

    public void execute() {
        log.info("Starting EirGrid poll for region={}", properties.region());

        final LocalDateTime now = LocalDateTime.now();
        final LocalDateTime from = now.minusMinutes(30);

        final Map<String, EirGridDataResponse> areaResponses = new HashMap<>();
        for (final String area : AREAS) {
            try {
                areaResponses.put(area, apiClient.fetchAreaData(area, from, now));
                Thread.sleep(properties.areaDelayMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Poll interrupted while fetching area={}", area);
                return;
            } catch (Exception e) {
                log.error("Failed to fetch EirGrid area={}", area, e);
            }
        }

        EirGridStatsResponse statsResponse = null;
        try {
            statsResponse = apiClient.fetchGenerationStats();
        } catch (Exception e) {
            log.warn("Failed to fetch generation stats, will compute renewable % from readings", e);
        }

        final Optional<EnergyReading> latest = mapper.toLatestReading(areaResponses, statsResponse);
        if (latest.isPresent()) {
            publishReadingUseCase.execute(latest.get());
            return;
        }

        log.warn("Time-series data unavailable, falling back to EirGrid stats endpoints");
        try {
            final EirGridStatsResponse demandStats = apiClient.fetchDemandStats();
            final EirGridStatsResponse genStats = statsResponse != null
                    ? statsResponse
                    : apiClient.fetchGenerationStats();
            final Optional<EnergyReading> fromStats = mapper.toReadingFromStats(demandStats, genStats);
            if (fromStats.isPresent()) {
                publishReadingUseCase.execute(fromStats.get());
                return;
            }
        } catch (Exception e) {
            log.error("Stats fallback also failed", e);
        }

        log.warn("No energy readings extracted from EirGrid");
    }
}
