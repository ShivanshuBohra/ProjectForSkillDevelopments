package com.enterprise.order.service;

import com.enterprise.order.domain.OrderStatus;
import com.enterprise.order.domain.PurchaseOrder;
import com.enterprise.order.dto.OrderResponse;
import com.enterprise.order.kafka.OrderEventPublisher;
import com.enterprise.order.mapper.OrderMapper;
import com.enterprise.order.repository.OrderRepository;
import com.enterprise.order.service.impl.OrderServiceImpl;
import com.enterprise.order.service.impl.PaymentClientServiceImpl;
import com.enterprise.order.service.payment.PaymentStrategyFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private PaymentClientServiceImpl paymentClientService;
    @Mock
    private OrderEventPublisher orderEventPublisher;
    @Mock
    private PaymentStrategyFactory paymentStrategyFactory;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void shouldReturnOrderById() {
        PurchaseOrder po = new PurchaseOrder();
        po.setOrderNumber("ORD-1");
        po.setCustomerName("John");
        po.setTotalAmount(new BigDecimal("100.00"));
        po.setStatus(OrderStatus.CREATED);

        OrderResponse response = new OrderResponse();
        response.setOrderNumber("ORD-1");

        when(orderRepository.findWithItemsById(1L)).thenReturn(Optional.of(po));
        when(orderMapper.toResponse(po)).thenReturn(response);

        OrderResponse actual = orderService.getById(1L);

        Assertions.assertEquals("ORD-1", actual.getOrderNumber());
    }
}
