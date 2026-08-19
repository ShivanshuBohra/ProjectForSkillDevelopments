package com.enterprise.order.repository;

import com.enterprise.order.domain.OrderStatus;
import com.enterprise.order.domain.PurchaseOrder;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<PurchaseOrder> hasCustomer(String customer) {
        return (root, query, cb) -> customer == null ? null : cb.like(cb.lower(root.get("customerName")), "%" + customer.toLowerCase() + "%");
    }

    public static Specification<PurchaseOrder> hasStatus(OrderStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<PurchaseOrder> minTotal(BigDecimal min) {
        return (root, query, cb) -> min == null ? null : cb.greaterThanOrEqualTo(root.get("totalAmount"), min);
    }

    public static Specification<PurchaseOrder> maxTotal(BigDecimal max) {
        return (root, query, cb) -> max == null ? null : cb.lessThanOrEqualTo(root.get("totalAmount"), max);
    }
}
