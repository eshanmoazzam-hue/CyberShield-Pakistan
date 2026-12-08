
package com.cybershield.repository;

import com.cybershield.domain.IncidentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentStatusHistoryRepository
        extends JpaRepository<IncidentStatusHistory, Long> {

    List<IncidentStatusHistory>
    findByIncidentIdOrderByChangedAtDesc(Long incidentId);
}
