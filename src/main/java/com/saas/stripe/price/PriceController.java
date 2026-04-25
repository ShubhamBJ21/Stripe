package com.saas.stripe.price;

import com.saas.stripe.common.dto.ApiResponse;
import com.saas.stripe.price.dto.CreatePriceRequest;
import com.saas.stripe.price.dto.PriceResponse;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @PostMapping
    public ResponseEntity<ApiResponse<PriceResponse>> createPrice(
            @Valid @RequestBody CreatePriceRequest request) throws StripeException {
        PriceResponse response = priceService.createPrice(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Price created successfully", response));
    }
}
