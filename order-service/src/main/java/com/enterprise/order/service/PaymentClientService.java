package com.enterprise.order.service;

import com.enterprise.order.dto.PaymentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.CompletableFuture;

public interface PaymentClientService {
    ResponseEntity<String> chargeWithRestTemplate(PaymentRequest request);
    ResponseEntity<String> chargeWithWebClient(PaymentRequest request);
    ResponseEntity<String> chargeWithFeign(PaymentRequest request);

    @Async("ioExecutor")
    CompletableFuture<ResponseEntity<String>> asyncCharge(PaymentRequest request);
}
