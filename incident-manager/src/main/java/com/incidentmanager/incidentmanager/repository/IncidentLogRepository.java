package com.incidentmanager.incidentmanager.repository;

import com.incidentmanager.incidentmanager.entity.IncidentLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentLogRepository extends JpaRepository<IncidentLog, Long> {

    List<IncidentLog> findByIncidentId(Long incidentId);
}
