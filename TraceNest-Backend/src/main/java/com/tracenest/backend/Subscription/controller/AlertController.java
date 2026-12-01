package com.tracenest.backend.Subscription.controller;

import com.tracenest.backend.Auth.security.UserDetailsImpl;
import com.tracenest.backend.Subscription.dto.CreateSubscriptionRequest;
import com.tracenest.backend.Subscription.dto.SubscriptionDto;
import com.tracenest.backend.Subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/subscriptions", "/api/v1/alerts/subscriptions"})
@RequiredArgsConstructor
public class AlertController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionDto> createSubscription(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody CreateSubscriptionRequest request) {
        SubscriptionDto created = subscriptionService.createSubscription(userDetails.getId(), request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Map<String, List<SubscriptionDto>>> getSubscriptions(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<SubscriptionDto> items = subscriptionService.getSubscriptions(userDetails.getId());
        return ResponseEntity.ok(Map.of("items", items));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SubscriptionDto> updateSubscription(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id,
            @RequestBody CreateSubscriptionRequest request) {
        SubscriptionDto updated = subscriptionService.updateSubscription(userDetails.getId(), id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable String id) {
        subscriptionService.deleteSubscription(userDetails.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
