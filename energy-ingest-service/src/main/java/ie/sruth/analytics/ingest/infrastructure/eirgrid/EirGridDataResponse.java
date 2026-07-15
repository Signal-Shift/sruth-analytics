package ie.sruth.analytics.ingest.infrastructure.eirgrid;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EirGridDataResponse(
        @JsonProperty("ErrorMessage") String errorMessage,
        @JsonProperty("LastUpdated") String lastUpdated,
        @JsonProperty("Rows") List<EirGridRow> rows,
        @JsonProperty("Status") String status
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EirGridRow(
            @JsonProperty("EffectiveTime") String effectiveTime,
            @JsonProperty("FieldName") String fieldName,
            @JsonProperty("Region") String region,
            @JsonProperty("Value") double value
    ) {
    }
}
