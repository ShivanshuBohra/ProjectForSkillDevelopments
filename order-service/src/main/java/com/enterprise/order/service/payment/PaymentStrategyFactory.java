package com.enterprise.order.service.payment;

import com.enterprise.order.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentStrategyFactory {

    private final Map<String, PaymentInvocationStrategy> byChannel = new HashMap<String, PaymentInvocationStrategy>();

    public PaymentStrategyFactory(List<PaymentInvocationStrategy> strategies) {
        for (PaymentInvocationStrategy strategy : strategies) {
            byChannel.put(strategy.channel(), strategy);
        }
    }

    public PaymentInvocationStrategy get(String channel) {
        PaymentInvocationStrategy strategy = byChannel.get(channel);
        if (strategy == null) {
            throw new BadRequestException("Unknown payment channel: " + channel);
        }
        return strategy;
    }
}
