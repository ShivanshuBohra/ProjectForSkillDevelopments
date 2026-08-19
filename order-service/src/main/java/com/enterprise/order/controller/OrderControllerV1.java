package com.enterprise.order.controller;

import com.enterprise.order.domain.OrderStatus;
import com.enterprise.order.dto.CreateOrderRequest;
import com.enterprise.order.dto.OrderResponse;
import com.enterprise.order.mvc.CurrentUser;
import com.enterprise.order.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderControllerV1 {

    private final OrderService orderService;

    public OrderControllerV1(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request, CurrentUser currentUser) {
        return ResponseEntity.ok(orderService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> search(
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) BigDecimal minTotal,
            @RequestParam(required = false) BigDecimal maxTotal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        return ResponseEntity.ok(orderService.search(customer, status, minTotal, maxTotal, pageable));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @RequestParam OrderStatus status,
                                                      @RequestParam(defaultValue = "false") boolean pessimistic) {
        return ResponseEntity.ok(orderService.updateStatus(id, status, pessimistic));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/aggregate-sequential")
    public CompletableFuture<ResponseEntity<OrderResponse>> aggregateSequential(@PathVariable Long id) {
        return orderService.aggregateSequential(id).thenApply(ResponseEntity::ok);
    }

    @GetMapping("/{id}/aggregate-parallel")
    public CompletableFuture<ResponseEntity<OrderResponse>> aggregateParallel(@PathVariable Long id) {
        return orderService.aggregateParallel(id).thenApply(ResponseEntity::ok);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<String> pay(@PathVariable Long id,
                                      @RequestParam(defaultValue = "FEIGN") String channel) {
        return orderService.pay(id, channel);
    }
}
