/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mashreq.sample.dto.PaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = SampleAppApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "server.port=8083",
                "audit.service-url=http://localhost:9999/audit"
        }
)
@AutoConfigureMockMvc
class PaymentAuditResilienceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPayment_shouldSucceedEvenWhenAuditServiceIsDown() throws Exception {
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("10.00"));
        request.setCurrency("AED");
        request.setBeneficiaryAccount("BEN-RESILIENCE");

        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").isNotEmpty())
                .andExpect(jsonPath("$.status").value("CREATED"));
    }
}
