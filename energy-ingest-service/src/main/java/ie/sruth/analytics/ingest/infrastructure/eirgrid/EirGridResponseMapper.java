package ie.sruth.analytics.ingest.infrastructure.eirgrid;

import ie.sruth.analytics.common.domain.EnergyReading;
import ie.sruth.analytics.ingest.infrastructure.config.IngestProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
public final class EirGridResponseMapper {

    private static final DateTimeFormatter EIRGRID_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH);

    private final IngestProperties properties;

    public EirGridResponseMapper(final IngestProperties properties) {
        this.properties = properties;
    }

    public Optional<EnergyReading> toLatestReading(
            final Map<String, EirGridDataResponse> areaResponses,
            final EirGridStatsResponse statsResponse) {

        final Map<String, Map<String, Double>> byTime = new HashMap<>();

        areaResponses.forEach((area, response) -> {
            if (response == null || response.rows() == null) {
                return;
            }
            for (final EirGridDataResponse.EirGridRow row : response.rows()) {
                byTime.computeIfAbsent(row.effectiveTime(), k -> new HashMap<>())
                        .put(normaliseFieldName(area, row.fieldName()), row.value());
            }
        });

        if (byTime.isEmpty()) {
            return Optional.empty();
        }

        final String latestTime = byTime.keySet().stream()
                .max(Comparator.comparing(this::parseTime))
                .orElseThrow();

        final Map<String, Double> values = byTime.get(latestTime);
        final BigDecimal demand = toBigDecimal(values.get("DEMAND"));
        final BigDecimal generation = toBigDecimal(values.get("GENERATION"));
        final BigDecimal wind = toBigDecimal(values.get("WIND"));

        final Map<String, BigDecimal> fuelMix = extractFuelMix(values);
        final BigDecimal renewablePct = resolveRenewablePercentage(values, statsResponse);

        return Optional.of(new EnergyReading(
                parseTime(latestTime),
                properties.region(),
                demand,
                wind,
                BigDecimal.ZERO,
                generation,
                renewablePct,
                fuelMix
        ));
    }

    /**
     * Builds a reading from stats endpoints when time-series /data calls are unavailable.
     */
    public Optional<EnergyReading> toReadingFromStats(
            final EirGridStatsResponse demandStats,
            final EirGridStatsResponse generationStats) {

        if (demandStats == null || generationStats == null) {
            return Optional.empty();
        }

        final BigDecimal demand = statValue(demandStats, "LATEST_DEMAND");
        final BigDecimal generation = statValue(generationStats, "LATEST_GENERATION");
        final BigDecimal renewablePct = statValue(generationStats, "RENEWABLE_GENERATION_PCT");

        if (demand.compareTo(BigDecimal.ZERO) == 0 && generation.compareTo(BigDecimal.ZERO) == 0) {
            return Optional.empty();
        }

        final Instant timestamp = parseTime(
                generationStats.lastUpdated() != null
                        ? generationStats.lastUpdated()
                        : demandStats.lastUpdated()
        );

        final Map<String, BigDecimal> fuelMix = new HashMap<>();
        final BigDecimal thermal = statValue(generationStats, "THERMAL_GENERATION_PCT");
        final BigDecimal importPct = statValue(generationStats, "NET_IMPORT_PCT");
        if (renewablePct.compareTo(BigDecimal.ZERO) > 0) {
            fuelMix.put("RENEWABLE", renewablePct);
        }
        if (thermal.compareTo(BigDecimal.ZERO) > 0) {
            fuelMix.put("GAS", thermal);
        }
        if (importPct.compareTo(BigDecimal.ZERO) > 0) {
            fuelMix.put("IMPORT", importPct);
        }

        final BigDecimal wind = generation.multiply(renewablePct)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return Optional.of(new EnergyReading(
                timestamp,
                properties.region(),
                demand,
                wind,
                BigDecimal.ZERO,
                generation,
                renewablePct,
                fuelMix
        ));
    }

    private BigDecimal statValue(final EirGridStatsResponse stats, final String fieldName) {
        if (stats.rows() == null) {
            return BigDecimal.ZERO;
        }
        for (final EirGridStatsResponse.EirGridStatsRow row : stats.rows()) {
            if (fieldName.equals(row.fieldName())) {
                return toBigDecimal(row.value());
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal resolveRenewablePercentage(
            final Map<String, Double> values,
            final EirGridStatsResponse statsResponse) {

        if (statsResponse != null && statsResponse.rows() != null) {
            for (final EirGridStatsResponse.EirGridStatsRow row : statsResponse.rows()) {
                if ("RENEWABLE_GENERATION_PCT".equals(row.fieldName())) {
                    return toBigDecimal(row.value());
                }
            }
        }

        final Double renewable = values.get("RENEWABLE");
        if (renewable != null) {
            return toBigDecimal(renewable);
        }

        final BigDecimal wind = toBigDecimal(values.get("WIND"));
        final BigDecimal generation = toBigDecimal(values.get("GENERATION"));
        if (generation.compareTo(BigDecimal.ZERO) > 0 && wind.compareTo(BigDecimal.ZERO) > 0) {
            return wind.multiply(BigDecimal.valueOf(100))
                    .divide(generation, 2, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO;
    }

    private Map<String, BigDecimal> extractFuelMix(final Map<String, Double> values) {
        final Map<String, BigDecimal> fuelMix = new HashMap<>();
        final List<String> fuelTypes = List.of("COAL", "GAS", "RENEWABLE", "IMPORT", "OTHER_FOSSIL", "PEAT");
        for (final String fuel : fuelTypes) {
            if (values.containsKey(fuel)) {
                fuelMix.put(fuel, toBigDecimal(values.get(fuel)));
            }
        }
        return fuelMix;
    }

    private String normaliseFieldName(final String area, final String fieldName) {
        if ("demandactual".equals(area)) {
            return "DEMAND";
        }
        if ("generationactual".equals(area)) {
            return "GENERATION";
        }
        if ("windactual".equals(area)) {
            return "WIND";
        }
        return fieldName.toUpperCase(Locale.ROOT);
    }

    private Instant parseTime(final String effectiveTime) {
        return LocalDateTime.parse(effectiveTime, EIRGRID_FORMAT).toInstant(ZoneOffset.UTC);
    }

    private BigDecimal toBigDecimal(final Double value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public List<EnergyReading> toReadings(final Map<String, EirGridDataResponse> areaResponses) {
        final Map<String, Map<String, Double>> byTime = new HashMap<>();

        areaResponses.forEach((area, response) -> {
            if (response == null || response.rows() == null) {
                return;
            }
            for (final EirGridDataResponse.EirGridRow row : response.rows()) {
                byTime.computeIfAbsent(row.effectiveTime(), k -> new HashMap<>())
                        .put(normaliseFieldName(area, row.fieldName()), row.value());
            }
        });

        final List<EnergyReading> readings = new ArrayList<>();
        byTime.forEach((time, values) -> {
            final BigDecimal demand = toBigDecimal(values.get("DEMAND"));
            final BigDecimal generation = toBigDecimal(values.get("GENERATION"));
            final BigDecimal wind = toBigDecimal(values.get("WIND"));
            final Map<String, BigDecimal> fuelMix = extractFuelMix(values);

            BigDecimal renewablePct = BigDecimal.ZERO;
            if (values.containsKey("RENEWABLE")) {
                renewablePct = toBigDecimal(values.get("RENEWABLE"));
            } else if (generation.compareTo(BigDecimal.ZERO) > 0) {
                renewablePct = wind.multiply(BigDecimal.valueOf(100))
                        .divide(generation, 2, RoundingMode.HALF_UP);
            }

            readings.add(new EnergyReading(
                    parseTime(time),
                    properties.region(),
                    demand,
                    wind,
                    BigDecimal.ZERO,
                    generation,
                    renewablePct,
                    fuelMix
            ));
        });

        readings.sort(Comparator.comparing(EnergyReading::timestamp));
        return readings;
    }
}
