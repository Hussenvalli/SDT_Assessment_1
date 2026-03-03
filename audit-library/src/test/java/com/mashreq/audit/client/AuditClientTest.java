/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.client;

import com.mashreq.audit.config.AuditProperties;
import com.mashreq.audit.model.AuditEvent;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AuditClientTest {

    @Test
    void publish_shouldPostAuditEvent() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();

        AuditProperties properties = new AuditProperties();
        properties.setServiceUrl("http://localhost:8081/audit");

        AuditClient client = new AuditClient(restTemplate, properties);

        server.expect(requestTo(properties.getServiceUrl()))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        assertDoesNotThrow(() -> client.publish(new AuditEvent()));
        server.verify();
    }

    @Test
    void publish_shouldNotThrowWhenServiceFails() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();

        AuditProperties properties = new AuditProperties();
        properties.setServiceUrl("http://localhost:8081/audit");

        AuditClient client = new AuditClient(restTemplate, properties);

        server.expect(requestTo(properties.getServiceUrl()))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        assertDoesNotThrow(() -> client.publish(new AuditEvent()));
        server.verify();
    }
}
