package com.taskforge.integration.email.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Client responsible for calling the external Email API.
 *
 * The API configuration is loaded from application.properties,
 * so secrets are not hardcoded in the source code.
 */
@Component
public class EmailApiClient {

    private final RestClient restClient;
    private final String apiToken;
    private final String senderEmail;
    private final boolean enabled;

    public EmailApiClient(
            @Value("${email.api.base-url:https://send.api.mailtrap.io/api}") String baseUrl,
            @Value("${email.api.token:CHANGE_ME}") String apiToken,
            @Value("${email.api.sender:noreply@taskforge.local}") String senderEmail,
            @Value("${email.api.enabled:false}") boolean enabled
    ) {
        this.restClient = RestClient.create(baseUrl);
        this.apiToken = apiToken;
        this.senderEmail = senderEmail;
        this.enabled = enabled;
    }

    /**
     * Sends a task reminder email through the configured external Email API.
     *
     * If email integration is disabled, the method returns without calling the external provider.
     *
     * @param recipientEmail target email address
     * @param subject email subject
     * @param body email body
     */
    public void sendEmail(String recipientEmail, String subject, String body) {
        if (!enabled) {
            return;
        }

        Map<String, Object> payload = Map.of(
                "from", Map.of(
                        "email", senderEmail,
                        "name", "TaskForge"
                ),
                "to", new Object[]{
                        Map.of("email", recipientEmail)
                },
                "subject", subject,
                "text", body
        );

        restClient.post()
                .uri("/send")
                .header("Authorization", "Bearer " + apiToken)
                .header("Content-Type", "application/json")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}