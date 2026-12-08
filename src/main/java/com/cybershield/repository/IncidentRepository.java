package com.cybershield.repository;

import com.cybershield.domain.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByReporterEmailOrderByCreatedAtDesc(String email);

    boolean existsByReferenceCode(String referenceCode);

    List<Incident> findAllByOrderByCreatedAtDesc();
}