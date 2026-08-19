package com.enterprise.payment.service;

import com.enterprise.payment.dto.ChargeRequest;

public interface PaymentService {
    String charge(ChargeRequest request);
}
