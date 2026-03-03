/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mashreq.audit.model.AuditEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import com.mashreq.sample.audit.AuditEventStore;
import com.mashreq.sample.dto.PaymentRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = SampleAppApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "server.port=8082",
                "audit.service-url=http://localhost:${server.port}/audit"
        }
)
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuditEventStore auditEventStore;

    @BeforeEach
    void setUp() {
        auditEventStore.clear();
    }

    @Test
    void createPayment_shouldReturnCreatedAndPublishAuditEvent() throws Exception {
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("100.50"));
        request.setCurrency("AED");
        request.setBeneficiaryAccount("BEN-123456");

        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").isNotEmpty())
                .andExpect(jsonPath("$.status").value("CREATED"));

        assertNotNull(auditEventStore.getLastEvent());
        assertEquals("CREATE_PAYMENT", auditEventStore.getLastEvent().getAction());
        assertNotNull(auditEventStore.getLastEvent().getResponse());
    }

    @Test
    void fullCrud_shouldReturnExpectedResponsesAndPublishAuditEvents() throws Exception {
        PaymentRequest create = new PaymentRequest();
        create.setAmount(new BigDecimal("50.00"));
        create.setCurrency("RS");
        create.setBeneficiaryAccount("Srivastava-100");

        String createResponse = mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode createdNode = objectMapper.readTree(createResponse);
        String paymentId = createdNode.get("paymentId").asText();

        mockMvc.perform(get("/api/v1/payments/{paymentId}", paymentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(paymentId));

        PaymentRequest update = new PaymentRequest();
        update.setAmount(new BigDecimal("75.25"));
        update.setCurrency("USD");
        update.setBeneficiaryAccount("BEN-200");

        mockMvc.perform(put("/api/v1/payments/{paymentId}", paymentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UPDATED"))
                .andExpect(jsonPath("$.amount").value(75.25));

        mockMvc.perform(delete("/api/v1/payments/{paymentId}", paymentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/payments/{paymentId}", paymentId))
                .andExpect(status().isNotFound());

        assertTrue(auditEventStore.getEvents().stream().map(AuditEvent::getAction).anyMatch("CREATE_PAYMENT"::equals));
        assertTrue(auditEventStore.getEvents().stream().map(AuditEvent::getAction).anyMatch("GET_PAYMENT"::equals));
        assertTrue(auditEventStore.getEvents().stream().map(AuditEvent::getAction).anyMatch("UPDATE_PAYMENT"::equals));
        assertTrue(auditEventStore.getEvents().stream().map(AuditEvent::getAction).anyMatch("DELETE_PAYMENT"::equals));
        assertTrue(auditEventStore.getEvents().stream().map(AuditEvent::getAction).anyMatch("GET_PAYMENT"::equals));
    }
}
