package com.feurle.ai.mcp.client;

import com.feurle.ai.mcp.config.OpenHabConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OpenHabClient {

    private final WebClient webClient;

    public OpenHabClient(OpenHabConfig config) {
        this.webClient = WebClient.builder()
                .baseUrl(config.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + config.getApiToken())
                .defaultHeader("Content-Type", "text/plain")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    /**
     * GET /items/{itemName}/state
     *
     * @param itemName
     * @return
     */
    public String getItemState(String itemName) {
        log.info("Fetching state for item: {}", itemName);
        try {
            return webClient.get()
                    .uri("/rest/items/{itemName}/state", itemName)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Error fetching state for {}: {} {}", itemName, e.getStatusCode(), e.getResponseBodyAsString());
            return "ERROR: " + e.getStatusCode() + " - " + e.getResponseBodyAsString();
        }
    }


    /**
     * Alle Items auflisten.
     * GET /items
     */
    public List<Map<String, Object>> getAllItems() {
        log.info("Fetching all items");
        try {
            return webClient.get()
                    .uri("/rest/items?fields=name,label,type,state")
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .cast(Map.class)
                    .map(m -> (Map<String, Object>) m)
                    .collectList()
                    .block();
        } catch (WebClientResponseException e) {
            log.error("Error fetching all items: {}", e.getResponseBodyAsString());
            return List.of(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    /**
     * Command an ein Item senden.
     * POST /items/{itemName}
     * Body: "ON" / "OFF" als plain text
     */
    public String sendCommand(String itemName, String command) {
        log.info("Sending command '{}' to item: {}", command, itemName);
        try {
            webClient.post()
                    .uri("/rest/items/{itemName}", itemName)
                    .bodyValue(command)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            return "OK: Command '" + command + "' sent to " + itemName;
        } catch (WebClientResponseException e) {
            log.error("Error sending command to {}: {} {}", itemName, e.getStatusCode(), e.getResponseBodyAsString());
            return "ERROR: " + e.getStatusCode() + " - " + e.getResponseBodyAsString();
        }
    }
}
