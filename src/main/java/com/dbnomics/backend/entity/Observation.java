package com.dbnomics.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="observations", uniqueConstraints=@UniqueConstraint(name="uk_observation_key", columnNames={"provider_code","dataset_code","series_code","period"}))
public class Observation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="provider_code", nullable=false) private String providerCode;
    @Column(name="dataset_code", nullable=false) private String datasetCode;
    @Column(name="series_code", nullable=false) private String seriesCode;
    @Column(nullable=false) private String period;
    @Column(precision=20, scale=2) private BigDecimal value;
    @Column(name="ingestion_date", nullable=false) private LocalDate ingestionDate;
    protected Observation() {}
    public Observation(String providerCode, String datasetCode, String seriesCode, String period, BigDecimal value, LocalDate ingestionDate) {
        this.providerCode=providerCode; this.datasetCode=datasetCode; this.seriesCode=seriesCode; this.period=period; this.value=value; this.ingestionDate=ingestionDate;
    }
    public Long getId(){return id;} public String getProviderCode(){return providerCode;} public String getDatasetCode(){return datasetCode;}
    public String getSeriesCode(){return seriesCode;} public String getPeriod(){return period;} public BigDecimal getValue(){return value;} public LocalDate getIngestionDate(){return ingestionDate;}
}
