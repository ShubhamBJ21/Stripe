package com.saas.stripe.webhook;

import com.saas.stripe.config.StripeConfig;
import com.saas.stripe.payment.PaymentService;
import com.saas.stripe.subscription.SubscriptionService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;
    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;
    private final StripeConfig stripeConfig;

    private static final int MAX_RETRIES = 3;

    @Transactional
    public void processWebhook(String payload, String sigHeader) {
        Event event;

        // 1. Verify Stripe signature
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            log.error("Webhook signature verification failed: {}", e.getMessage());
            throw new RuntimeException("Invalid Stripe signature");
        }

        String eventId = event.getId();
        String eventType = event.getType();
        log.info("Webhook received: eventId={}, type={}", eventId, eventType);

        // 2. Idempotency check — skip if already processed
        if (webhookEventRepository.existsByStripeEventId(eventId)) {
            log.warn("Duplicate webhook event detected, skipping: {}", eventId);
            return;
        }

        // 3. Store the event
        WebhookEventEntity webhookEvent = WebhookEventEntity.builder()
                .stripeEventId(eventId)
                .eventType(eventType)
                .payload(payload)
                .processed(false)
                .build();
        webhookEventRepository.save(webhookEvent);

        // 4. Process with retry
        int attempt = 0;
        boolean success = false;
        while (attempt < MAX_RETRIES && !success) {
            attempt++;
            try {
                handleEvent(event);
                success = true;
            } catch (Exception e) {
                log.error("Webhook processing failed (attempt {}/{}): eventId={}, error={}",
                        attempt, MAX_RETRIES, eventId, e.getMessage(), e);
                if (attempt >= MAX_RETRIES) {
                    log.error("Max retries reached for webhook event: {}", eventId);
                }
            }
        }

        // 5. Mark as processed
        webhookEvent.setProcessed(success);
        webhookEvent.setProcessedAt(LocalDateTime.now());
        webhookEventRepository.save(webhookEvent);

        if (success) {
            log.info("Webhook event processed successfully: {}", eventId);
        } else {
            log.error("Webhook event processing failed after {} retries: {}", MAX_RETRIES, eventId);
        }
    }

    private void handleEvent(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = deserializer.getObject().orElse(null);

        if (stripeObject == null) {
            log.warn("Unable to deserialize event data for: {}", event.getId());
            return;
        }

        switch (event.getType()) {
            case "payment_intent.succeeded" -> handlePaymentIntentSucceeded((PaymentIntent) stripeObject);
            case "payment_intent.payment_failed" -> handlePaymentIntentFailed((PaymentIntent) stripeObject);
            case "invoice.paid" -> handleInvoicePaid((Invoice) stripeObject);
            case "invoice.payment_failed" -> handleInvoicePaymentFailed((Invoice) stripeObject);
            case "customer.subscription.updated" -> handleSubscriptionUpdated((Subscription) stripeObject);
            case "customer.subscription.deleted" -> handleSubscriptionDeleted((Subscription) stripeObject);
            default -> log.info("Unhandled event type: {}", event.getType());
        }
    }

    private void handlePaymentIntentSucceeded(PaymentIntent paymentIntent) {
        log.info("Payment succeeded: pi={}, amount={}", paymentIntent.getId(), paymentIntent.getAmount());
        paymentService.updatePaymentStatus(paymentIntent.getId(), "succeeded");
    }

    private void handlePaymentIntentFailed(PaymentIntent paymentIntent) {
        log.warn("Payment failed: pi={}", paymentIntent.getId());
        paymentService.updatePaymentStatus(paymentIntent.getId(), "failed");
    }

    private void handleInvoicePaid(Invoice invoice) {
        log.info("Invoice paid: id={}, subscription={}", invoice.getId(), invoice.getSubscription());
        if (invoice.getSubscription() != null) {
            subscriptionService.updateSubscriptionStatus(invoice.getSubscription(), "active");
        }
    }

    private void handleInvoicePaymentFailed(Invoice invoice) {
        log.warn("Invoice payment failed: id={}, subscription={}", invoice.getId(), invoice.getSubscription());
        if (invoice.getSubscription() != null) {
            subscriptionService.updateSubscriptionStatus(invoice.getSubscription(), "past_due");
        }
    }

    private void handleSubscriptionUpdated(Subscription subscription) {
        log.info("Subscription updated: id={}, status={}", subscription.getId(), subscription.getStatus());
        subscriptionService.updateSubscriptionStatus(subscription.getId(), subscription.getStatus());
    }

    private void handleSubscriptionDeleted(Subscription subscription) {
        log.info("Subscription deleted: id={}", subscription.getId());
        subscriptionService.updateSubscriptionStatus(subscription.getId(), "canceled");
    }
}
