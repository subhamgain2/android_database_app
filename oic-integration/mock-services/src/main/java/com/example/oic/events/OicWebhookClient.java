package com.example.oic.events;

import com.example.oic.config.OicProperties;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class OicWebhookClient {

    private static final Logger log = LoggerFactory.getLogger(OicWebhookClient.class);

    private final OicProperties properties;
    private final RestTemplate restTemplate;

    public OicWebhookClient(OicProperties properties) {
        this.properties = properties;
        this.restTemplate = new RestTemplate();
    }

    @Async
    public void publishOrderEvent(OrderEvent event) {
        String url = properties.getWebhookUrl();
        if (url == null || url.isBlank()) {
            log.info("OIC_WEBHOOK_URL not set — skipping webhook for event {}", event.eventId());
            return;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (properties.getWebhookBasicUser() != null && !properties.getWebhookBasicUser().isBlank()) {
            String token = properties.getWebhookBasicUser() + ":" + properties.getWebhookBasicPassword();
            String encoded = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
            headers.set(HttpHeaders.AUTHORIZATION, "Basic " + encoded);
        }

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url, new HttpEntity<>(event, headers), String.class);
            log.info("OIC webhook {} -> HTTP {}", event.eventId(), response.getStatusCode().value());
        } catch (Exception ex) {
            log.error("OIC webhook failed for event {}: {}", event.eventId(), ex.getMessage());
        }
    }
}
