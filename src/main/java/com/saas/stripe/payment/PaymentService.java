package com.saas.stripe.payment;

import com.saas.stripe.common.exception.ResourceNotFoundException;
import com.saas.stripe.payment.dto.ConfirmPaymentRequest;
import com.saas.stripe.payment.dto.CreatePaymentIntentRequest;
import com.saas.stripe.payment.dto.PaymentResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentConfirmParams;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse createPaymentIntent(CreatePaymentIntentRequest request) throws StripeException {
        log.info("Creating PaymentIntent: amount={}, currency={}, customer={}",
                request.getAmount(), request.getCurrency(), request.getCustomerId());

        PaymentIntentCreateParams.Builder paramsBuilder = PaymentIntentCreateParams.builder()
                .setAmount(request.getAmount())
                .setCurrency(request.getCurrency())
                .setCustomer(request.getCustomerId())
                .addPaymentMethodType("card")
                .setDescription(request.getDescription());

        PaymentIntent paymentIntent = PaymentIntent.create(paramsBuilder.build());
        log.info("PaymentIntent created: id={}, status={}", paymentIntent.getId(), paymentIntent.getStatus());

        // Persist locally
        PaymentEntity entity = PaymentEntity.builder()
                .stripePaymentIntentId(paymentIntent.getId())
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(paymentIntent.getStatus())
                .description(request.getDescription())
                .build();

        entity = paymentRepository.save(entity);
        log.info("Payment persisted locally with id: {}", entity.getId());

        return PaymentResponse.builder()
                .id(entity.getId())
                .stripePaymentIntentId(paymentIntent.getId())
                .clientSecret(paymentIntent.getClientSecret())
                .orderId(entity.getOrderId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(paymentIntent.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    @Transactional
    public PaymentResponse confirmPayment(ConfirmPaymentRequest request) throws StripeException {
        log.info("Confirming PaymentIntent: {}", request.getPaymentIntentId());

        PaymentIntent paymentIntent = PaymentIntent.retrieve(request.getPaymentIntentId());

        PaymentIntentConfirmParams.Builder confirmBuilder = PaymentIntentConfirmParams.builder();
        if (request.getPaymentMethodId() != null) {
            confirmBuilder.setPaymentMethod(request.getPaymentMethodId());
        }
        // For testing: use a default payment method type
        confirmBuilder.setReturnUrl("https://example.com/return");

        paymentIntent = paymentIntent.confirm(confirmBuilder.build());
        log.info("PaymentIntent confirmed: status={}", paymentIntent.getStatus());

        // Update local record
        PaymentEntity entity = paymentRepository.findByStripePaymentIntentId(request.getPaymentIntentId())
                .orElse(null);
        if (entity != null) {
            entity.setStatus(paymentIntent.getStatus());
            if (paymentIntent.getPaymentMethod() != null) {
                entity.setPaymentMethod(paymentIntent.getPaymentMethod());
            }
            paymentRepository.save(entity);
        }

        return PaymentResponse.builder()
                .stripePaymentIntentId(paymentIntent.getId())
                .amount(paymentIntent.getAmount())
                .currency(paymentIntent.getCurrency())
                .status(paymentIntent.getStatus())
                .build();
    }

    public PaymentResponse getPaymentDetails(String paymentIntentId) throws StripeException {
        log.info("Fetching PaymentIntent details: {}", paymentIntentId);

        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

        // Also fetch local record for enrichment
        PaymentEntity entity = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElse(null);

        return PaymentResponse.builder()
                .id(entity != null ? entity.getId() : null)
                .stripePaymentIntentId(paymentIntent.getId())
                .orderId(entity != null ? entity.getOrderId() : null)
                .amount(paymentIntent.getAmount())
                .currency(paymentIntent.getCurrency())
                .status(paymentIntent.getStatus())
                .paymentMethod(paymentIntent.getPaymentMethod())
                .createdAt(entity != null ? entity.getCreatedAt() : null)
                .build();
    }

    @Transactional
    public void updatePaymentStatus(String paymentIntentId, String status) {
        paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .ifPresent(entity -> {
                    entity.setStatus(status);
                    paymentRepository.save(entity);
                    log.info("Payment {} status updated to: {}", paymentIntentId, status);
                });
    }
}
