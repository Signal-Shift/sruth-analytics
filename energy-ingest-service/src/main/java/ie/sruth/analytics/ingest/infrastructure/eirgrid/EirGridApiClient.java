package ie.sruth.analytics.ingest.infrastructure.eirgrid;

import ie.sruth.analytics.ingest.infrastructure.config.IngestProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public final class EirGridApiClient {

    private static final Logger log = LoggerFactory.getLogger(EirGridApiClient.class);
    private static final DateTimeFormatter EIRGRID_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH);

    private final WebClient webClient;
    private final IngestProperties properties;

    public EirGridApiClient(final IngestProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.eirgrid().baseUrl())
                .defaultHeader(HttpHeaders.USER_AGENT,
                        "Mozilla/5.0 (compatible; IrishEnergyDashboard/1.0; +https://github.com/Signal-Shift/sruth-analytics)")
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
    }

    public EirGridDataResponse fetchAreaData(final String area, final LocalDateTime from, final LocalDateTime to) {
        final String dateFrom = formatDate(from);
        final String dateTo = formatDate(to);
        final String uri = "/data?area=%s&region=%s&datefrom=%s&dateto=%s"
                .formatted(area, properties.region(), dateFrom, dateTo);

        log.debug("Fetching EirGrid area={} from={} to={}", area, dateFrom, dateTo);

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(EirGridDataResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(3)))
                .block(Duration.ofSeconds(30));
    }

    public EirGridStatsResponse fetchDemandStats() {
        final String uri = "/stats?area=DemandStats&region=" + properties.region();
        log.debug("Fetching EirGrid demand stats for region={}", properties.region());

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(EirGridStatsResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(3)))
                .block(Duration.ofSeconds(30));
    }

    public EirGridStatsResponse fetchGenerationStats() {
        final String uri = "/stats?area=GenerationStats&region=" + properties.region();
        log.debug("Fetching EirGrid generation stats for region={}", properties.region());

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(EirGridStatsResponse.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(3)))
                .block(Duration.ofSeconds(30));
    }

    private static String formatDate(final LocalDateTime dateTime) {
        // EirGrid requires '+' for spaces and '%3A' for colons in query params
        return EIRGRID_FORMAT.format(dateTime)
                .replace(" ", "+")
                .replace(":", "%3A");
    }
}
