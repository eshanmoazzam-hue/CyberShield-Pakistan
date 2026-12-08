
package com.cybershield.repository;

import com.cybershield.domain.ThreatAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThreatAlertRepository
        extends JpaRepository<ThreatAlert, Long> {

    List<ThreatAlert> findByPublishedTrueOrderByCreatedAtDesc();

    List<ThreatAlert> findAllByOrderByCreatedAtDesc();
}
