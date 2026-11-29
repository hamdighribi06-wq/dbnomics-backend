package com.dbnomics.backend.service;

import com.dbnomics.backend.client.DbnomicsClient;
import com.dbnomics.backend.dto.DbnomicsApiResponse;
import com.dbnomics.backend.entity.Observation;
import com.dbnomics.backend.processor.ObservationProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class IngestionService {
    private final DbnomicsClient client; private final ObservationProcessor processor; private final JdbcTemplate jdbc;
    @Value("${dbnomics.api.provider-code}") private String provider;
    @Value("${dbnomics.api.dataset-code}") private String dataset;
    @Value("${dbnomics.api.series-code}") private String series;
    public IngestionService(DbnomicsClient client, ObservationProcessor processor, JdbcTemplate jdbc) {
        this.client=client; this.processor=processor; this.jdbc=jdbc;
    }
    public List<Observation> fetchProcessed() {
        DbnomicsApiResponse response=client.fetchSeries(provider,dataset,series);
        DbnomicsApiResponse.SeriesDocument doc=response.series().docs().get(0);
        List<String> periods=doc.period(); List<Object> values=doc.value();
        if(periods==null || values==null) return List.of();
        List<Observation> result=new ArrayList<>();
        for(int i=0;i<Math.min(periods.size(),values.size());i++) {
            Observation observation=processor.process(provider,dataset,doc.seriesCode(),periods.get(i),values.get(i));
            if(observation!=null) result.add(observation);
        }
        return result;
    }
    public void upsert(Observation observation) {
        jdbc.update("""
            INSERT INTO observations(provider_code,dataset_code,series_code,period,value,ingestion_date)
            VALUES (?,?,?,?,?,?)
            ON CONFLICT (provider_code,dataset_code,series_code,period)
            DO UPDATE SET value=EXCLUDED.value, ingestion_date=EXCLUDED.ingestion_date
            """, observation.getProviderCode(), observation.getDatasetCode(), observation.getSeriesCode(),
            observation.getPeriod(), observation.getValue(), observation.getIngestionDate());
    }
    public int saveAll(List<Observation> observations) { observations.forEach(this::upsert); return observations.size(); }
}
