package com.dbnomics.backend.controller;

import com.dbnomics.backend.dto.ObservationDto;
import com.dbnomics.backend.repository.ObservationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/observations")
public class ObservationController {
    private final ObservationRepository repository;
    public ObservationController(ObservationRepository repository) { this.repository=repository; }
    @GetMapping public Map<String,Object> getObservations(
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="50") int size) {
        int safePage=Math.max(0,page), safeSize=Math.min(200,Math.max(1,size));
        var result=repository.findAllByOrderByPeriodDesc(PageRequest.of(safePage,safeSize));
        return Map.of("content",result.getContent().stream().map(o -> new ObservationDto(o.getId(),o.getProviderCode(),o.getDatasetCode(),o.getSeriesCode(),o.getPeriod(),o.getValue(),o.getIngestionDate())).toList(),
                "page",result.getNumber(),"size",result.getSize(),"totalElements",result.getTotalElements(),"totalPages",result.getTotalPages());
    }
}
