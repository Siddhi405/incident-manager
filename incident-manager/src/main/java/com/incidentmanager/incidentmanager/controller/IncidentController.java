package com.incidentmanager.incidentmanager.controller;

import com.incidentmanager.incidentmanager.dto.IncidentUpdateRequest;
import com.incidentmanager.incidentmanager.entity.Incident;
import com.incidentmanager.incidentmanager.entity.IncidentLog;
import com.incidentmanager.incidentmanager.exception.IncidentNotFoundException;
import com.incidentmanager.incidentmanager.repository.IncidentLogRepository;
import com.incidentmanager.incidentmanager.repository.IncidentRepository;
import com.incidentmanager.incidentmanager.service.ResolvedNotificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/incident")
public class IncidentController {

    private final IncidentRepository repository;
    private final IncidentLogRepository logRepository;
    private final ResolvedNotificationService resolvedNotificationService;

    public IncidentController(IncidentRepository repository,
                              IncidentLogRepository logRepository,
                              ResolvedNotificationService resolvedNotificationService) {
        this.repository = repository;
        this.logRepository = logRepository;
        this.resolvedNotificationService = resolvedNotificationService;
    }

    // Calculate SLA Deadline based on severity
    private LocalDateTime calculateSlaDeadline(String severity) {
        return switch (severity) {
            case "CRITICAL" -> LocalDateTime.now().plusMinutes(15);
            case "HIGH" -> LocalDateTime.now().plusMinutes(30);
            case "MEDIUM" -> LocalDateTime.now().plusHours(2);
            case "LOW" -> LocalDateTime.now().plusHours(24);
            default -> LocalDateTime.now().plusHours(1);
        };
    }

    // CREATE INCIDENT
    @PostMapping
    public Incident createIncident(@RequestBody Incident incident) {
        incident.setStatus("OPEN");
        incident.setCreatedAt(LocalDateTime.now());
        incident.setSlaDeadline(calculateSlaDeadline(incident.getSeverity()));
        return repository.save(incident);
    }

    // GET ALL INCIDENTS
    @GetMapping
    public List<Incident> getAll() {
        return repository.findAll();
    }

    // GET INCIDENT BY ID
    @GetMapping("/{id}")
    public Incident getIncidentById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IncidentNotFoundException("Incident not found with id: " + id));
    }

    // UPDATE INCIDENT + AUDIT LOG
    @PutMapping("/{id}")
    public Incident updateIncident(@PathVariable Long id,
                                   @Valid @RequestBody IncidentUpdateRequest request) {

        Incident incident = repository.findById(id)
                .orElseThrow(() ->
                        new IncidentNotFoundException("Incident not found with id: " + id));

        String oldStatus = incident.getStatus();

        incident.setStatus(request.getStatus());
        incident.setAiSummary(request.getAiSummary());

        Incident updated = repository.save(incident);

        IncidentLog log = new IncidentLog();
        log.setIncidentId(id);
        log.setOldStatus(oldStatus);
        log.setNewStatus(request.getStatus());
        log.setUpdatedBy("SYSTEM");
        log.setUpdatedAt(LocalDateTime.now());
        logRepository.save(log);

        return updated;
    }

    // DELETE INCIDENT
    @DeleteMapping("/{id}")
    public String deleteIncident(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new IncidentNotFoundException("Incident not found with id: " + id);
        }
        repository.deleteById(id);
        return "Incident deleted successfully";
    }

    // GET AUDIT LOGS FOR INCIDENT
    @GetMapping("/{id}/logs")
    public List<IncidentLog> getLogs(@PathVariable Long id) {
        return logRepository.findByIncidentId(id);
    }

    // RESOLVE INCIDENT + NOTIFY n8n
    @PutMapping("/{id}/resolve")
    public Incident resolveIncident(@PathVariable Long id) {

        Incident incident = repository.findById(id)
                .orElseThrow(() ->
                        new IncidentNotFoundException("Incident not found with id: " + id));

        String oldStatus = incident.getStatus();

        if ("RESOLVED".equals(oldStatus)) {
            throw new RuntimeException("Incident already resolved");
        }

        incident.setStatus("RESOLVED");
        Incident updated = repository.save(incident);

        // Save Audit Log
        IncidentLog log = new IncidentLog();
        log.setIncidentId(id);
        log.setOldStatus(oldStatus);
        log.setNewStatus("RESOLVED");
        log.setUpdatedBy("ADMIN");
        log.setUpdatedAt(LocalDateTime.now());
        logRepository.save(log);

        // Notify n8n for resolution email
        resolvedNotificationService.notifyResolved(updated);

        return updated;
    }
}
