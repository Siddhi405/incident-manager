package com.incidentmanager.incidentmanager.repository;

import com.incidentmanager.incidentmanager.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
