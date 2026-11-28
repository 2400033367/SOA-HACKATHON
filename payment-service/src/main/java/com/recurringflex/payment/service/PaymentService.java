package com.recurringflex.payment.service;

import com.recurringflex.payment.entity.Payment;
import com.recurringflex.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment makePayment(Payment payment) {
        payment.setId(null);
        payment.setStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());
        return repository.save(payment);
    }

    public List<Payment> getAll() {
        return repository.findAll();
    }

    public List<Payment> getByUser(Long userId) {
        return repository.findByUserId(userId);
    }
}
