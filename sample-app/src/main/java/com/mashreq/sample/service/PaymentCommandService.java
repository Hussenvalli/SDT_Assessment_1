/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample.service;

import com.mashreq.audit.annotation.Auditable;
import com.mashreq.sample.dto.PaymentRequest;
import com.mashreq.sample.dto.PaymentResponse;

public interface PaymentCommandService {

    @Auditable(action = "CREATE_PAYMENT")
    PaymentResponse createPayment(PaymentRequest request);

    @Auditable(action = "UPDATE_PAYMENT")
    PaymentResponse updatePayment(String paymentId, PaymentRequest request);

    @Auditable(action = "DELETE_PAYMENT")
    void deletePayment(String paymentId);
}
