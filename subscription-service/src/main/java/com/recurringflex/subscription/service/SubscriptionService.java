package com.recurringflex.subscription.service;

import com.recurringflex.subscription.entity.Subscription;
import com.recurringflex.subscription.repository.SubscriptionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {
    private final SubscriptionRepository repository;

    public SubscriptionService(SubscriptionRepository repository) {
        this.repository = repository;
    }

    public Subscription create(Subscription s) {
        s.setId(null);
        s.setStartDate(LocalDate.now());
        s.setExpiryDate(LocalDate.now().plusMonths(1));
        s.setStatus("ACTIVE");
        return repository.save(s);
    }

    public List<Subscription> getAll() {
        return repository.findAll();
    }

    public Subscription getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
    }

    public List<Subscription> getByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    public Subscription cancel(Long id) {
        Subscription s = getById(id);
        s.setStatus("CANCELLED");
        return repository.save(s);
    }

    public Subscription renew(Long id) {
        Subscription s = getById(id);
        LocalDate base = s.getExpiryDate().isAfter(LocalDate.now())
                ? s.getExpiryDate() : LocalDate.now();
        s.setExpiryDate(base.plusMonths(1));
        s.setStatus("ACTIVE");
        return repository.save(s);
    }

    @Scheduled(fixedRate = 10000)
    public void expireSubscriptions() {
        for (Subscription s : repository.findAll()) {
            if ("ACTIVE".equals(s.getStatus())
                    && !s.getExpiryDate().isAfter(LocalDate.now())) {
                s.setStatus("EXPIRED");
                repository.save(s);
            }
        }
    }
}
