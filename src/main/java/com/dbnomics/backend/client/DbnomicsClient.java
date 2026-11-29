package com.dbnomics.backend.client;

import com.dbnomics.backend.dto.DbnomicsApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DbnomicsClient {
    private final RestClient client;
    public DbnomicsClient(RestClient.Builder builder, @Value("${dbnomics.api.base-url}") String baseUrl) {
        this.client=builder.baseUrl(baseUrl).build();
    }
    public DbnomicsApiResponse fetchSeries(String provider, String dataset, String series) {
        DbnomicsApiResponse response=client.get()
                .uri(uriBuilder -> uriBuilder.path("/series/{provider}/{dataset}/{series}")
                        .queryParam("observations", "true").build(provider,dataset,series))
                .retrieve().body(DbnomicsApiResponse.class);
        if(response==null || response.series()==null || response.series().docs()==null || response.series().docs().isEmpty())
            throw new IllegalStateException("DBnomics n'a retourné aucune série.");
        return response;
    }
}
