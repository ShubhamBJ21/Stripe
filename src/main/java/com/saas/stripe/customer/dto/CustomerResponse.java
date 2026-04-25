package com.saas.stripe.customer.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CustomerResponse {
    private Long id;
    private String stripeCustomerId;
    private String email;
    private String name;
    private String phone;
    private LocalDateTime createdAt;
}
