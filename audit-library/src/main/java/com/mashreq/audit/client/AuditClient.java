/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.client;

import com.mashreq.audit.model.AuditEvent;
import com.mashreq.audit.config.AuditProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Client responsible for sending audit events
 * to external Audit Service
 */
public class AuditClient implements AuditEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AuditClient.class);

    private final RestTemplate restTemplate;
    private final String serviceUrl;

    public AuditClient(RestTemplate restTemplate, AuditProperties properties) {
        this.restTemplate = restTemplate;
        this.serviceUrl = properties.getServiceUrl();
    }

    /**
     * Sends audit event to audit service.
     * Failure of audit service will NOT affect application flow.
     */
    public void publish(AuditEvent event) {
        try {
            restTemplate.postForEntity(
                    serviceUrl,
                    event,
                    Void.class
            );
        } catch (Exception ex) {
            log.warn("Audit service unavailable at {}. Skipping action '{}': {}", serviceUrl, event.getAction(), ex.getMessage());
        }
    }
}
