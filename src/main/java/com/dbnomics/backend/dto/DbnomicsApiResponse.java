package com.dbnomics.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record DbnomicsApiResponse(SeriesContainer series) {
    public record SeriesContainer(List<SeriesDocument> docs) {}
    public record SeriesDocument(
            @JsonProperty("series_code") String seriesCode,
            List<String> period,
            List<Object> value) {}
}
