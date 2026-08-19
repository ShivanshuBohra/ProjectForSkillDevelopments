package com.enterprise.order.service.payment;

import com.enterprise.order.dto.PaymentRequest;
import com.enterprise.order.service.PaymentClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class RestTemplatePaymentStrategy implements PaymentInvocationStrategy {

    private final PaymentClientService paymentClientService;

    public RestTemplatePaymentStrategy(PaymentClientService paymentClientService) {
        this.paymentClientService = paymentClientService;
    }

    @Override
    public String channel() {
        return "REST_TEMPLATE";
    }

    @Override
    public ResponseEntity<String> invoke(PaymentRequest request) {
        return paymentClientService.chargeWithRestTemplate(request);
    }
}
