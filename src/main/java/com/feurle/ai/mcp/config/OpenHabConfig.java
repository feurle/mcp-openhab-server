package com.feurle.ai.mcp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "openhab")
public class OpenHabConfig {
    private String baseUrl;
    private String apiToken;
}
