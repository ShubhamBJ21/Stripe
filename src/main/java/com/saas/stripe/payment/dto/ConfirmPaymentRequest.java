package com.saas.stripe.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmPaymentRequest {

    @NotBlank(message = "Payment Intent ID is required")
    private String paymentIntentId;

    private String paymentMethodId;
}
