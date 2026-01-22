package com.incidentmanager.incidentmanager.service;

import com.incidentmanager.incidentmanager.entity.Incident;
import com.incidentmanager.incidentmanager.entity.IncidentLog;
import com.incidentmanager.incidentmanager.repository.IncidentLogRepository;
import com.incidentmanager.incidentmanager.repository.IncidentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SlaEscalationService {

    private final IncidentRepository repository;
    private final IncidentLogRepository logRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public SlaEscalationService(IncidentRepository repository,
                                IncidentLogRepository logRepository) {
        this.repository = repository;
        this.logRepository = logRepository;
    }

    @Scheduled(fixedRate = 60000) // every 1 minute
    public void checkForEscalation() {

        List<Incident> incidents = repository.findAll();

        for (Incident incident : incidents) {

            if (incident.getSlaDeadline() != null
                    && incident.getStatus().equals("PROCESSING")
                    && LocalDateTime.now().isAfter(incident.getSlaDeadline())) {

                String oldStatus = incident.getStatus();

                incident.setStatus("ESCALATED");
                repository.save(incident);

                IncidentLog log = new IncidentLog();
                log.setIncidentId(incident.getId());
                log.setOldStatus(oldStatus);
                log.setNewStatus("ESCALATED");
                log.setUpdatedBy("SYSTEM");
                log.setUpdatedAt(LocalDateTime.now());
                logRepository.save(log);

                sendEscalationToN8n(incident);
            }
        }
    }
    private void sendEscalationToN8n(Incident incident) {
        System.out.println("Calling n8n for incident: " + incident.getId());

        Map<String, Object> payload = new HashMap<>();
        payload.put("id", incident.getId());
        payload.put("title", incident.getTitle());
        payload.put("severity", incident.getSeverity());
        payload.put("status", incident.getStatus());
        payload.put("slaDeadline", incident.getSlaDeadline());

        try {
            restTemplate.postForObject(
                    "http://localhost:5678/webhook/incident-escalation",
                    payload,
                    String.class
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
