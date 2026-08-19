package com.enterprise.gateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping("/fallback/orders")
    public ResponseEntity<String> ordersFallback() {
        return ResponseEntity.status(503).body("Order service unavailable from gateway fallback");
    }

    @GetMapping("/fallback/payments")
    public ResponseEntity<String> paymentsFallback() {
        return ResponseEntity.status(503).body("Payment service unavailable from gateway fallback");
    }
}
