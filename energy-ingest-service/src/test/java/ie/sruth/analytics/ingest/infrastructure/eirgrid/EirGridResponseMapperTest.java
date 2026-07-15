package ie.sruth.analytics.ingest.infrastructure.eirgrid;

import ie.sruth.analytics.ingest.infrastructure.config.IngestProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class EirGridResponseMapperTest {

    private final EirGridResponseMapper mapper = new EirGridResponseMapper(
            new IngestProperties(300000, "ROI", new IngestProperties.EirGridProperties("http://test"), 500)
    );

    @Test
    void shouldMapLatestReading_whenAreaResponsesAreProvided() {
        // Arrange
        final String time = "15-Jul-2026 12:00:00";
        final Map<String, EirGridDataResponse> responses = Map.of(
                "demandactual", dataResponse(time, "DEMAND", 4500),
                "generationactual", dataResponse(time, "GENERATION", 4600),
                "windactual", dataResponse(time, "WIND", 2000),
                "fuelmix", dataResponse(time, "RENEWABLE", 44.5)
        );

        final EirGridStatsResponse stats = new EirGridStatsResponse(
                null,
                time,
                List.of(new EirGridStatsResponse.EirGridStatsRow(time, "RENEWABLE_GENERATION_PCT", "ROI", 44.5)),
                "Success"
        );

        // Act
        final Optional<ie.sruth.analytics.common.domain.EnergyReading> result =
                mapper.toLatestReading(responses, stats);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().demandMw()).isEqualByComparingTo(BigDecimal.valueOf(4500));
        assertThat(result.get().windGenerationMw()).isEqualByComparingTo(BigDecimal.valueOf(2000));
        assertThat(result.get().renewablePercentage()).isEqualByComparingTo(BigDecimal.valueOf(44.5));
        assertThat(result.get().region()).isEqualTo("ROI");
    }

    @Test
    void shouldReturnEmpty_whenNoRowsPresent() {
        // Arrange
        final Map<String, EirGridDataResponse> responses = Map.of(
                "demandactual", new EirGridDataResponse(null, null, List.of(), "Success")
        );

        // Act
        final Optional<ie.sruth.analytics.common.domain.EnergyReading> result =
                mapper.toLatestReading(responses, null);

        // Assert
        assertThat(result).isEmpty();
    }

    private EirGridDataResponse dataResponse(final String time, final String field, final double value) {
        return new EirGridDataResponse(
                null,
                time,
                List.of(new EirGridDataResponse.EirGridRow(time, field, "ROI", value)),
                "Success"
        );
    }
}
