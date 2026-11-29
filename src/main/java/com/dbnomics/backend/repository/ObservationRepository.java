package com.dbnomics.backend.repository;

import com.dbnomics.backend.entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ObservationRepository extends JpaRepository<Observation, Long> {
    Page<Observation> findAllByOrderByPeriodDesc(Pageable pageable);
}
