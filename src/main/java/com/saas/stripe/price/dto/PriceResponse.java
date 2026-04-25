package com.saas.stripe.price.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PriceResponse {
    private String stripePriceId;
    private Long unitAmount;
    private String currency;
    private String interval;
    private String productId;
    private Boolean active;
}
