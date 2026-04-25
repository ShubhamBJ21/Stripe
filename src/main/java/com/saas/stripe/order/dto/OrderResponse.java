package com.saas.stripe.order.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private Long customerId;
    private Long amount;
    private String currency;
    private String status;
    private String description;
    private LocalDateTime createdAt;
}
