package com.saas.stripe.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private Long id;
    private String stripePaymentIntentId;
    private String clientSecret;
    private Long orderId;
    private Long amount;
    private String currency;
    private String status;
    private String paymentMethod;
    private LocalDateTime createdAt;
}
