package com.saas.stripe.webhook;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WebhookEventRepository extends JpaRepository<WebhookEventEntity, Long> {
    Optional<WebhookEventEntity> findByStripeEventId(String stripeEventId);

    boolean existsByStripeEventId(String stripeEventId);
}
