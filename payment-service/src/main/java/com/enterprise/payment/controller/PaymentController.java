package com.enterprise.payment.controller;

import com.enterprise.payment.dto.ChargeRequest;
import com.enterprise.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/charge")
    public ResponseEntity<String> charge(@Valid @RequestBody ChargeRequest request) {
        return ResponseEntity.ok(paymentService.charge(request));
    }
}
