package com.saas.stripe.product.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductResponse {
    private Long id;
    private String stripeProductId;
    private String name;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;
}
