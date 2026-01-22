package com.incidentmanager.incidentmanager.service;

import com.incidentmanager.incidentmanager.entity.Incident;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class ResolvedNotificationService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void notifyResolved(Incident incident) {

        Map<String, Object> payload = new HashMap<>();
        payload.put("id", incident.getId());
        payload.put("title", incident.getTitle());
        payload.put("severity", incident.getSeverity());
        payload.put("status", incident.getStatus());

        try {
            restTemplate.postForObject(
                    "http://localhost:5678/webhook/incident-resolved",
                    payload,
                    String.class
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
