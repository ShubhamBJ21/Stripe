package com.saas.stripe.refund;

import com.saas.stripe.refund.dto.CreateRefundRequest;
import com.saas.stripe.refund.dto.RefundResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.param.RefundCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RefundService {

    public RefundResponse createRefund(CreateRefundRequest request) throws StripeException {
        log.info("Creating refund for PaymentIntent: {}, amount: {}",
                request.getPaymentIntentId(), request.getAmount() != null ? request.getAmount() : "FULL");

        RefundCreateParams.Builder paramsBuilder = RefundCreateParams.builder()
                .setPaymentIntent(request.getPaymentIntentId());

        // Partial refund: set specific amount; Full refund: omit amount
        if (request.getAmount() != null) {
            paramsBuilder.setAmount(request.getAmount());
        }

        if (request.getReason() != null) {
            RefundCreateParams.Reason reason = switch (request.getReason().toLowerCase()) {
                case "duplicate" -> RefundCreateParams.Reason.DUPLICATE;
                case "fraudulent" -> RefundCreateParams.Reason.FRAUDULENT;
                default -> RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER;
            };
            paramsBuilder.setReason(reason);
        }

        Refund refund = Refund.create(paramsBuilder.build());
        log.info("Refund created: id={}, status={}, amount={}",
                refund.getId(), refund.getStatus(), refund.getAmount());

        return RefundResponse.builder()
                .refundId(refund.getId())
                .paymentIntentId(request.getPaymentIntentId())
                .amount(refund.getAmount())
                .currency(refund.getCurrency())
                .status(refund.getStatus())
                .reason(request.getReason())
                .build();
    }
}
