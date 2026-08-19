package com.enterprise.order.service.impl;

import com.enterprise.order.client.PaymentFeignClient;
import com.enterprise.order.dto.PaymentRequest;
import com.enterprise.order.service.PaymentClientService;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@Service
public class PaymentClientServiceImpl implements PaymentClientService {

    private final RestTemplate restTemplate;
    private final WebClient paymentWebClient;
    private final PaymentFeignClient paymentFeignClient;

    public PaymentClientServiceImpl(RestTemplate restTemplate, WebClient paymentWebClient, PaymentFeignClient paymentFeignClient) {
        this.restTemplate = restTemplate;
        this.paymentWebClient = paymentWebClient;
        this.paymentFeignClient = paymentFeignClient;
    }

    @Override
    @CircuitBreaker(name = "payment", fallbackMethod = "fallbackCharge")
    @Retry(name = "payment")
    @Bulkhead(name = "payment")
    public ResponseEntity<String> chargeWithRestTemplate(PaymentRequest request) {
        return restTemplate.exchange("http://payment-service/api/v1/payments/charge", HttpMethod.POST, new HttpEntity<PaymentRequest>(request), String.class);
    }

    @Override
    @CircuitBreaker(name = "payment", fallbackMethod = "fallbackCharge")
    @Retry(name = "payment")
    public ResponseEntity<String> chargeWithWebClient(PaymentRequest request) {
        String body = paymentWebClient.post().uri("/api/v1/payments/charge").bodyValue(request)
                .retrieve().bodyToMono(String.class).block();
        return ResponseEntity.ok(body);
    }

    @Override
    @CircuitBreaker(name = "payment", fallbackMethod = "fallbackCharge")
    @Retry(name = "payment")
    public ResponseEntity<String> chargeWithFeign(PaymentRequest request) {
        return paymentFeignClient.charge(request);
    }

    @Override
    @Async("ioExecutor")
    @TimeLimiter(name = "payment")
    public CompletableFuture<ResponseEntity<String>> asyncCharge(PaymentRequest request) {
        return CompletableFuture.completedFuture(chargeWithFeign(request));
    }

    public ResponseEntity<String> fallbackCharge(PaymentRequest request, Throwable throwable) {
        return ResponseEntity.status(503).body("Payment service unavailable fallback: " + throwable.getClass().getSimpleName());
    }
}
