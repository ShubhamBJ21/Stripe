package com.saas.stripe.subscription.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class SubscriptionResponse {
    private Long id;
    private String stripeSubscriptionId;
    private String customerId;
    private String priceId;
    private String status;
    private LocalDateTime currentPeriodStart;
    private LocalDateTime currentPeriodEnd;
    private LocalDateTime trialEnd;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
}
