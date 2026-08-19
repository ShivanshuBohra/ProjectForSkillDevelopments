package com.enterprise.order.service.payment;

import com.enterprise.order.dto.PaymentRequest;
import com.enterprise.order.service.PaymentClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class WebClientPaymentStrategy implements PaymentInvocationStrategy {

    private final PaymentClientService paymentClientService;

    public WebClientPaymentStrategy(PaymentClientService paymentClientService) {
        this.paymentClientService = paymentClientService;
    }

    @Override
    public String channel() {
        return "WEB_CLIENT";
    }

    @Override
    public ResponseEntity<String> invoke(PaymentRequest request) {
        return paymentClientService.chargeWithWebClient(request);
    }
}
