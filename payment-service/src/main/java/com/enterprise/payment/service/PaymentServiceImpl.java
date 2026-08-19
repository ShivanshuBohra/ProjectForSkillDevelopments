package com.enterprise.payment.service;

import com.enterprise.payment.domain.PaymentStatus;
import com.enterprise.payment.domain.PaymentTransaction;
import com.enterprise.payment.dto.ChargeRequest;
import com.enterprise.payment.repository.PaymentTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentTransactionRepository repository;

    public PaymentServiceImpl(PaymentTransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public String charge(ChargeRequest request) {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setOrderNumber(request.getOrderNumber());
        tx.setAmount(request.getAmount());
        tx.setStatus(PaymentStatus.APPROVED);
        repository.save(tx);
        return "APPROVED:" + tx.getOrderNumber();
    }
}
