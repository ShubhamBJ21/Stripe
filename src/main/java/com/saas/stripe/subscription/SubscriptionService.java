package com.saas.stripe.subscription;

import com.saas.stripe.common.exception.ResourceNotFoundException;
import com.saas.stripe.customer.CustomerEntity;
import com.saas.stripe.customer.CustomerRepository;
import com.saas.stripe.subscription.dto.CreateSubscriptionRequest;
import com.saas.stripe.subscription.dto.SubscriptionResponse;
import com.saas.stripe.subscription.dto.UpdateSubscriptionRequest;
import com.stripe.exception.StripeException;
import com.stripe.model.Subscription;
import com.stripe.model.SubscriptionItem;
import com.stripe.param.SubscriptionCancelParams;
import com.stripe.param.SubscriptionCreateParams;
import com.stripe.param.SubscriptionUpdateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) throws StripeException {
        log.info("Creating subscription: customer={}, price={}", request.getCustomerId(), request.getPriceId());

        SubscriptionCreateParams.Builder paramsBuilder = SubscriptionCreateParams.builder()
                .setCustomer(request.getCustomerId())
                .addItem(SubscriptionCreateParams.Item.builder()
                        .setPrice(request.getPriceId())
                        .build());

        // Trial support
        if (request.getTrialPeriodDays() != null && request.getTrialPeriodDays() > 0) {
            paramsBuilder.setTrialPeriodDays((long) request.getTrialPeriodDays());
            log.info("Trial period set: {} days", request.getTrialPeriodDays());
        }

        Subscription stripeSub = Subscription.create(paramsBuilder.build());
        log.info("Stripe subscription created: id={}, status={}", stripeSub.getId(), stripeSub.getStatus());

        // Find local customer by stripe ID
        CustomerEntity customer = customerRepository.findByStripeCustomerId(request.getCustomerId())
                .orElse(null);

        SubscriptionEntity entity = SubscriptionEntity.builder()
                .stripeSubscriptionId(stripeSub.getId())
                .customerId(customer != null ? customer.getId() : null)
                .stripePriceId(request.getPriceId())
                .status(stripeSub.getStatus())
                .currentPeriodStart(toLocalDateTime(stripeSub.getCurrentPeriodStart()))
                .currentPeriodEnd(toLocalDateTime(stripeSub.getCurrentPeriodEnd()))
                .trialEnd(stripeSub.getTrialEnd() != null ? toLocalDateTime(stripeSub.getTrialEnd()) : null)
                .build();

        entity = subscriptionRepository.save(entity);
        log.info("Subscription persisted locally with id: {}", entity.getId());

        return mapToResponse(entity, request.getCustomerId());
    }

    public SubscriptionResponse getSubscription(String subscriptionId) throws StripeException {
        log.info("Fetching subscription: {}", subscriptionId);

        Subscription stripeSub = Subscription.retrieve(subscriptionId);

        SubscriptionEntity entity = subscriptionRepository.findByStripeSubscriptionId(subscriptionId)
                .orElse(null);

        return SubscriptionResponse.builder()
                .id(entity != null ? entity.getId() : null)
                .stripeSubscriptionId(stripeSub.getId())
                .customerId(stripeSub.getCustomer())
                .priceId(entity != null ? entity.getStripePriceId() : null)
                .status(stripeSub.getStatus())
                .currentPeriodStart(toLocalDateTime(stripeSub.getCurrentPeriodStart()))
                .currentPeriodEnd(toLocalDateTime(stripeSub.getCurrentPeriodEnd()))
                .trialEnd(stripeSub.getTrialEnd() != null ? toLocalDateTime(stripeSub.getTrialEnd()) : null)
                .createdAt(entity != null ? entity.getCreatedAt() : null)
                .build();
    }

    @Transactional
    public SubscriptionResponse cancelSubscription(String subscriptionId) throws StripeException {
        log.info("Cancelling subscription: {}", subscriptionId);

        Subscription stripeSub = Subscription.retrieve(subscriptionId);
        stripeSub = stripeSub.cancel(SubscriptionCancelParams.builder().build());
        log.info("Stripe subscription cancelled: status={}", stripeSub.getStatus());

        // Update local record
        subscriptionRepository.findByStripeSubscriptionId(subscriptionId)
                .ifPresent(entity -> {
                    entity.setStatus(stripeSub.getStatus());
                    entity.setCancelledAt(LocalDateTime.now());
                    subscriptionRepository.save(entity);
                });

        SubscriptionEntity entity = subscriptionRepository.findByStripeSubscriptionId(subscriptionId)
                .orElse(null);

        return SubscriptionResponse.builder()
                .id(entity != null ? entity.getId() : null)
                .stripeSubscriptionId(stripeSub.getId())
                .customerId(stripeSub.getCustomer())
                .status(stripeSub.getStatus())
                .cancelledAt(entity != null ? entity.getCancelledAt() : null)
                .build();
    }

    @Transactional
    public SubscriptionResponse updateSubscription(String subscriptionId, UpdateSubscriptionRequest request)
            throws StripeException {
        log.info("Updating subscription {}: newPrice={}", subscriptionId, request.getNewPriceId());

        Subscription stripeSub = Subscription.retrieve(subscriptionId);

        // Get the first subscription item to update
        String itemId = stripeSub.getItems().getData().stream()
                .findFirst()
                .map(SubscriptionItem::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription item not found for: " + subscriptionId));

        SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                .addItem(SubscriptionUpdateParams.Item.builder()
                        .setId(itemId)
                        .setPrice(request.getNewPriceId())
                        .build())
                .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.ALWAYS_INVOICE)
                .build();

        stripeSub = stripeSub.update(params);
        log.info("Stripe subscription updated: status={}", stripeSub.getStatus());

        // Update local record
        subscriptionRepository.findByStripeSubscriptionId(subscriptionId)
                .ifPresent(entity -> {
                    entity.setStripePriceId(request.getNewPriceId());
                    entity.setStatus(stripeSub.getStatus());
                    entity.setCurrentPeriodStart(toLocalDateTime(stripeSub.getCurrentPeriodStart()));
                    entity.setCurrentPeriodEnd(toLocalDateTime(stripeSub.getCurrentPeriodEnd()));
                    subscriptionRepository.save(entity);
                });

        SubscriptionEntity entity = subscriptionRepository.findByStripeSubscriptionId(subscriptionId)
                .orElse(null);

        return SubscriptionResponse.builder()
                .id(entity != null ? entity.getId() : null)
                .stripeSubscriptionId(stripeSub.getId())
                .customerId(stripeSub.getCustomer())
                .priceId(request.getNewPriceId())
                .status(stripeSub.getStatus())
                .currentPeriodStart(toLocalDateTime(stripeSub.getCurrentPeriodStart()))
                .currentPeriodEnd(toLocalDateTime(stripeSub.getCurrentPeriodEnd()))
                .createdAt(entity != null ? entity.getCreatedAt() : null)
                .build();
    }

    @Transactional
    public void updateSubscriptionStatus(String stripeSubscriptionId, String status) {
        subscriptionRepository.findByStripeSubscriptionId(stripeSubscriptionId)
                .ifPresent(entity -> {
                    entity.setStatus(status);
                    if ("canceled".equals(status)) {
                        entity.setCancelledAt(LocalDateTime.now());
                    }
                    subscriptionRepository.save(entity);
                    log.info("Subscription {} status updated to: {}", stripeSubscriptionId, status);
                });
    }

    private SubscriptionResponse mapToResponse(SubscriptionEntity entity, String stripeCustomerId) {
        return SubscriptionResponse.builder()
                .id(entity.getId())
                .stripeSubscriptionId(entity.getStripeSubscriptionId())
                .customerId(stripeCustomerId)
                .priceId(entity.getStripePriceId())
                .status(entity.getStatus())
                .currentPeriodStart(entity.getCurrentPeriodStart())
                .currentPeriodEnd(entity.getCurrentPeriodEnd())
                .trialEnd(entity.getTrialEnd())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private LocalDateTime toLocalDateTime(Long epochSeconds) {
        if (epochSeconds == null)
            return null;
        return Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
}
