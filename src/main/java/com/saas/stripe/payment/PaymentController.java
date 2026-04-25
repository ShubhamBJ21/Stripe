package com.saas.stripe.payment;

import com.saas.stripe.common.dto.ApiResponse;
import com.saas.stripe.payment.dto.ConfirmPaymentRequest;
import com.saas.stripe.payment.dto.CreatePaymentIntentRequest;
import com.saas.stripe.payment.dto.PaymentResponse;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent")
    public ResponseEntity<ApiResponse<PaymentResponse>> createPaymentIntent(
            @Valid @RequestBody CreatePaymentIntentRequest request) throws StripeException {
        PaymentResponse response = paymentService.createPaymentIntent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment intent created successfully", response));
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<PaymentResponse>> confirmPayment(
            @Valid @RequestBody ConfirmPaymentRequest request) throws StripeException {
        PaymentResponse response = paymentService.confirmPayment(request);
        return ResponseEntity.ok(ApiResponse.ok("Payment confirmed", response));
    }

    @GetMapping("/{paymentIntentId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentDetails(
            @PathVariable String paymentIntentId) throws StripeException {
        PaymentResponse response = paymentService.getPaymentDetails(paymentIntentId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
