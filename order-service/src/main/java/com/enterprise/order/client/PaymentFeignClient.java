package com.enterprise.order.client;

import com.enterprise.order.dto.PaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${clients.payment.base-url}", path = "/api/v1/payments")
public interface PaymentFeignClient {

    @PostMapping("/charge")
    ResponseEntity<String> charge(@RequestBody PaymentRequest request);
}
