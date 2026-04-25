package com.saas.stripe.refund.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRefundRequest {

    @NotBlank(message = "Payment Intent ID is required")
    private String paymentIntentId;

    /** Amount in smallest currency unit. Null for full refund. */
    private Long amount;

    private String reason;
}
