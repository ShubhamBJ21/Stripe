package com.saas.stripe.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateSubscriptionRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Price ID is required")
    private String priceId;

    /** Optional trial period in days */
    private Integer trialPeriodDays;
}
