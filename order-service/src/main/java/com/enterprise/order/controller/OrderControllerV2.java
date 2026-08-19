package com.enterprise.order.controller;

import com.enterprise.order.dto.OrderResponse;
import com.enterprise.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/orders")
public class OrderControllerV2 {

    private final OrderService orderService;

    public OrderControllerV2(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getWithVersionHeader(@PathVariable Long id) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();
        builder.header("X-API-Version", "v2");
        return builder.body(orderService.getById(id));
    }
}
