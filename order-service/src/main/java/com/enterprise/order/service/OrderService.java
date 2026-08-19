package com.enterprise.order.service;

import com.enterprise.order.domain.OrderStatus;
import com.enterprise.order.dto.CreateOrderRequest;
import com.enterprise.order.dto.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public interface OrderService {
    OrderResponse create(CreateOrderRequest request);
    OrderResponse updateStatus(Long id, OrderStatus status, boolean pessimistic);
    OrderResponse getById(Long id);
    void delete(Long id);
    Page<OrderResponse> search(String customer, OrderStatus status, BigDecimal minTotal, BigDecimal maxTotal, Pageable pageable);

    CompletableFuture<OrderResponse> aggregateSequential(Long id);
    CompletableFuture<OrderResponse> aggregateParallel(Long id);
    ResponseEntity<String> pay(Long id, String channel);
}
