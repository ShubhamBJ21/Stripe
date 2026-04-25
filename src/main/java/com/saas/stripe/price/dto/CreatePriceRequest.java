package com.saas.stripe.price.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePriceRequest {

    @NotNull(message = "Unit amount is required")
    @Min(value = 1, message = "Unit amount must be at least 1")
    private Long unitAmount;

    @NotBlank(message = "Currency is required")
    private String currency = "inr";

    @NotBlank(message = "Interval is required (month, year, week, day)")
    private String interval;

    @NotBlank(message = "Product ID is required")
    private String productId;
}
