package com.saas.stripe.payment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentIntentRequest {

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be at least 1")
    private Long amount;

    @NotBlank(message = "Currency is required")
    private String currency = "inr";

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    private Long orderId;

    private String description;
}
