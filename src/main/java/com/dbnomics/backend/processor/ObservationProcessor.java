package com.dbnomics.backend.processor;

import com.dbnomics.backend.entity.Observation;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Component
public class ObservationProcessor {
    public Observation process(String provider, String dataset, String series, String period, Object rawValue) {
        if (period == null || period.isBlank() || rawValue == null) return null;
        String text = rawValue.toString().trim();
        if (text.isEmpty() || text.equalsIgnoreCase("NA") || text.equalsIgnoreCase("null")) return null;
        try {
            BigDecimal value = new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
            return new Observation(provider, dataset, series, period, value, LocalDate.now());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
