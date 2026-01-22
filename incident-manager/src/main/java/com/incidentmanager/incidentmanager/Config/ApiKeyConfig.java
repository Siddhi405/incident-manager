package com.incidentmanager.incidentmanager.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyConfig {

    @Value("${security.api.key}")
    private String apiKey;

    public String getApiKey() {
        return apiKey;
    }
}
