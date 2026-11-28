package com.recurringflex.subscription.controller;

import com.recurringflex.subscription.entity.Subscription;
import com.recurringflex.subscription.service.SubscriptionService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {
    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @PostMapping
    public Subscription create(@RequestBody Subscription s) {
        return service.create(s);
    }

    @GetMapping
    public List<Subscription> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Subscription getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/user/{userId}")
    public List<Subscription> getByUser(@PathVariable Long userId) {
        return service.getByUser(userId);
    }

    @PutMapping("/{id}/cancel")
    public Subscription cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PutMapping("/{id}/renew")
    public Subscription renew(@PathVariable Long id) {
        return service.renew(id);
    }
}
