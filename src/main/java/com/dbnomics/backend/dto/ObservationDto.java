package com.dbnomics.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ObservationDto(Long id, String providerCode, String datasetCode,
                            String seriesCode, String period, BigDecimal value,
                            LocalDate ingestionDate) {}
