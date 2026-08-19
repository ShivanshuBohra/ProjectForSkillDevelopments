package com.enterprise.order.mapper;

import com.enterprise.order.domain.OrderItem;
import com.enterprise.order.domain.PurchaseOrder;
import com.enterprise.order.dto.OrderItemResponse;
import com.enterprise.order.dto.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(PurchaseOrder order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setCustomerName(order.getCustomerName());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setVersion(order.getVersion());
        List<OrderItemResponse> itemResponses = new ArrayList<OrderItemResponse>();
        for (OrderItem item : order.getItems()) {
            OrderItemResponse itemResponse = new OrderItemResponse();
            itemResponse.setId(item.getId());
            itemResponse.setSku(item.getSku());
            itemResponse.setProductName(item.getProductName());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setUnitPrice(item.getUnitPrice());
            itemResponses.add(itemResponse);
        }
        response.setItems(itemResponses);
        return response;
    }
}
