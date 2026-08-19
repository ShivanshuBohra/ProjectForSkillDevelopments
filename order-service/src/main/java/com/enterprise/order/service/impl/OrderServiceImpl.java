package com.enterprise.order.service.impl;

import com.enterprise.order.domain.OrderItem;
import com.enterprise.order.domain.OrderStatus;
import com.enterprise.order.domain.PurchaseOrder;
import com.enterprise.order.dto.CreateOrderRequest;
import com.enterprise.order.dto.OrderItemRequest;
import com.enterprise.order.dto.OrderResponse;
import com.enterprise.order.exception.ResourceNotFoundException;
import com.enterprise.order.kafka.OrderEventPublisher;
import com.enterprise.order.mapper.OrderMapper;
import com.enterprise.order.repository.OrderRepository;
import com.enterprise.order.repository.OrderSpecifications;
import com.enterprise.order.service.OrderService;
import com.enterprise.order.service.payment.PaymentStrategyFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final PaymentClientServiceImpl paymentClientService;
    private final OrderEventPublisher orderEventPublisher;
    private final PaymentStrategyFactory paymentStrategyFactory;

    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper,
                            PaymentClientServiceImpl paymentClientService,
                            OrderEventPublisher orderEventPublisher,
                            PaymentStrategyFactory paymentStrategyFactory) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.paymentClientService = paymentClientService;
        this.orderEventPublisher = orderEventPublisher;
        this.paymentStrategyFactory = paymentStrategyFactory;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    @CachePut(cacheNames = "orders", key = "#result.id")
    public OrderResponse create(CreateOrderRequest request) {
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderNumber(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomerName(request.getCustomerName());
        order.setStatus(OrderStatus.CREATED);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest reqItem : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setSku(reqItem.getSku());
            item.setProductName(reqItem.getProductName());
            item.setQuantity(reqItem.getQuantity());
            item.setUnitPrice(reqItem.getUnitPrice());
            order.addItem(item);
            total = total.add(reqItem.getUnitPrice().multiply(BigDecimal.valueOf(reqItem.getQuantity())));
        }
        order.setTotalAmount(total);

        PurchaseOrder saved = orderRepository.save(order);
        orderEventPublisher.publishOrderCreated(saved.getOrderNumber(), saved.getTotalAmount());
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CachePut(cacheNames = "orders", key = "#id")
    public OrderResponse updateStatus(Long id, OrderStatus status, boolean pessimistic) {
        PurchaseOrder order = pessimistic
                ? orderRepository.findByIdForUpdate(id).orElseThrow(functionNotFound(id))
                : orderRepository.findById(id).orElseThrow(functionNotFound(id));
        order.setStatus(status);
        return orderMapper.toResponse(order);
    }

    private java.util.function.Supplier<ResourceNotFoundException> functionNotFound(Long id) {
        return new java.util.function.Supplier<ResourceNotFoundException>() {
            @Override
            public ResourceNotFoundException get() {
                return new ResourceNotFoundException("Order not found: " + id);
            }
        };
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "orders", key = "#id")
    public OrderResponse getById(Long id) {
        PurchaseOrder order = orderRepository.findWithItemsById(id).orElseThrow(functionNotFound(id));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "orders", key = "#id")
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> search(String customer, OrderStatus status, BigDecimal minTotal, BigDecimal maxTotal, Pageable pageable) {
        Specification<PurchaseOrder> specification = Specification.where(OrderSpecifications.hasCustomer(customer))
                .and(OrderSpecifications.hasStatus(status))
                .and(OrderSpecifications.minTotal(minTotal))
                .and(OrderSpecifications.maxTotal(maxTotal));
        return orderRepository.findAll(specification, pageable).map(orderMapper::toResponse);
    }

    @Override
    @Async("ioExecutor")
    public CompletableFuture<OrderResponse> aggregateSequential(Long id) {
        OrderResponse order = getById(id);
        paymentClientService.chargeWithFeign(new com.enterprise.order.dto.PaymentRequest() {{
            setOrderNumber(order.getOrderNumber());
            setAmount(order.getTotalAmount());
        }});
        return CompletableFuture.completedFuture(order);
    }

    @Override
    @Async("ioExecutor")
    public CompletableFuture<OrderResponse> aggregateParallel(Long id) {
        CompletableFuture<OrderResponse> orderFuture = CompletableFuture.supplyAsync(new java.util.function.Supplier<OrderResponse>() {
            @Override
            public OrderResponse get() {
                return getById(id);
            }
        });
        CompletableFuture<Void> paymentFuture = orderFuture.thenCompose(new java.util.function.Function<OrderResponse, CompletableFuture<Void>>() {
            @Override
            public CompletableFuture<Void> apply(OrderResponse order) {
                com.enterprise.order.dto.PaymentRequest request = new com.enterprise.order.dto.PaymentRequest();
                request.setOrderNumber(order.getOrderNumber());
                request.setAmount(order.getTotalAmount());
                return paymentClientService.asyncCharge(request).thenAccept(new java.util.function.Consumer<org.springframework.http.ResponseEntity<String>>() {
                    @Override
                    public void accept(org.springframework.http.ResponseEntity<String> stringResponseEntity) {
                        // fire-and-forget payment side call for demo purpose
                    }
                });
            }
        });
        return CompletableFuture.allOf(orderFuture, paymentFuture).thenApply(new java.util.function.Function<Void, OrderResponse>() {
            @Override
            public OrderResponse apply(Void unused) {
                return orderFuture.join();
            }
        });
    }

    @Override
    public ResponseEntity<String> pay(Long id, String channel) {
        OrderResponse order = getById(id);
        com.enterprise.order.dto.PaymentRequest request = new com.enterprise.order.dto.PaymentRequest();
        request.setOrderNumber(order.getOrderNumber());
        request.setAmount(order.getTotalAmount());
        return paymentStrategyFactory.get(channel).invoke(request);
    }
}
