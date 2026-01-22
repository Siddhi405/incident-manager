package com.incidentmanager.incidentmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IncidentUpdateRequest {

    @NotBlank(message = "Status cannot be empty")
    private String status;

    @NotBlank(message = "AI summary cannot be empty")
    @Size(min = 5, message = "AI summary must be at least 5 characters")
    private String aiSummary;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }
}
