package com.tracenest.backend.Subscription.repository;

import com.tracenest.backend.Subscription.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    List<Subscription> findByUserIdOrderByCreatedAtDesc(String userId);
}
