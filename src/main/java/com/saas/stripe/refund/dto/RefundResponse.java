package com.saas.stripe.refund.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RefundResponse {
    private String refundId;
    private String paymentIntentId;
    private Long amount;
    private String currency;
    private String status;
    private String reason;
}
