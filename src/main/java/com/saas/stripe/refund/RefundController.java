package com.saas.stripe.refund;

import com.saas.stripe.common.dto.ApiResponse;
import com.saas.stripe.refund.dto.CreateRefundRequest;
import com.saas.stripe.refund.dto.RefundResponse;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    public ResponseEntity<ApiResponse<RefundResponse>> createRefund(
            @Valid @RequestBody CreateRefundRequest request) throws StripeException {
        RefundResponse response = refundService.createRefund(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Refund processed successfully", response));
    }
}
