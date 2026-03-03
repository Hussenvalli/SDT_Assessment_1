/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample.service;

import com.mashreq.audit.annotation.Auditable;
import com.mashreq.sample.dto.PaymentRequest;
import com.mashreq.sample.dto.PaymentResponse;
import com.mashreq.sample.exception.PaymentNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final Map<String, PaymentResponse> payments = new ConcurrentHashMap<>();

    @Override
    @Auditable(action = "CREATE_PAYMENT")
    public PaymentResponse createPayment(PaymentRequest request) {
        String paymentId = UUID.randomUUID().toString();
        PaymentResponse response = toResponse(paymentId, request, "CREATED", "Payment created successfully");
        payments.put(paymentId, response);
        return response;
    }

    @Override
    @Auditable(action = "GET_PAYMENT")
    public PaymentResponse getPayment(String paymentId) {
        PaymentResponse response = payments.get(paymentId);
        if (response == null) {
            throw new PaymentNotFoundException(paymentId);
        }
        return response;
    }

    @Override
    @Auditable(action = "UPDATE_PAYMENT")
    public PaymentResponse updatePayment(String paymentId, PaymentRequest request) {
        PaymentResponse existing = payments.get(paymentId);
        if (existing == null) {
            throw new PaymentNotFoundException(paymentId);
        }

        PaymentResponse updated = toResponse(paymentId, request, "UPDATED", "Payment updated successfully");
        payments.put(paymentId, updated);
        return updated;
    }

    @Override
    @Auditable(action = "DELETE_PAYMENT")
    public void deletePayment(String paymentId) {
        PaymentResponse removed = payments.remove(paymentId);
        if (removed == null) {
            throw new PaymentNotFoundException(paymentId);
        }
    }

    private PaymentResponse toResponse(
            String paymentId,
            PaymentRequest request,
            String status,
            String message
    ) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(paymentId);
        response.setStatus(status);
        response.setAmount(request.getAmount());
        response.setCurrency(request.getCurrency());
        response.setBeneficiaryAccount(request.getBeneficiaryAccount());
        response.setMessage(message);
        return response;
    }
}
