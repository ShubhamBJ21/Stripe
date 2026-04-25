package com.saas.stripe.subscription.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateSubscriptionRequest {

    @NotBlank(message = "New Price ID is required for upgrade/downgrade")
    private String newPriceId;
}
