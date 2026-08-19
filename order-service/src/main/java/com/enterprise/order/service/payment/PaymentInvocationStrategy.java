package com.enterprise.order.service.payment;

import com.enterprise.order.dto.PaymentRequest;
import org.springframework.http.ResponseEntity;

public interface PaymentInvocationStrategy {
    String channel();
    ResponseEntity<String> invoke(PaymentRequest request);
}
