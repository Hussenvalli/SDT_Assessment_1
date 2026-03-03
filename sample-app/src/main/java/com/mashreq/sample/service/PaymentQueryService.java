/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample.service;

import com.mashreq.audit.annotation.Auditable;
import com.mashreq.sample.dto.PaymentResponse;

public interface PaymentQueryService {

    @Auditable(action = "GET_PAYMENT")
    PaymentResponse getPayment(String paymentId);
}
