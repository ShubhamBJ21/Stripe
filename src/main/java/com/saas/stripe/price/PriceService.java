package com.saas.stripe.price;

import com.saas.stripe.price.dto.CreatePriceRequest;
import com.saas.stripe.price.dto.PriceResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Price;
import com.stripe.param.PriceCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PriceService {

    public PriceResponse createPrice(CreatePriceRequest request) throws StripeException {
        log.info("Creating Stripe price for product: {}, amount: {}, interval: {}",
                request.getProductId(), request.getUnitAmount(), request.getInterval());

        PriceCreateParams.Recurring.Interval interval = switch (request.getInterval().toLowerCase()) {
            case "month" -> PriceCreateParams.Recurring.Interval.MONTH;
            case "year" -> PriceCreateParams.Recurring.Interval.YEAR;
            case "week" -> PriceCreateParams.Recurring.Interval.WEEK;
            case "day" -> PriceCreateParams.Recurring.Interval.DAY;
            default -> throw new IllegalArgumentException("Invalid interval: " + request.getInterval());
        };

        PriceCreateParams params = PriceCreateParams.builder()
                .setUnitAmount(request.getUnitAmount())
                .setCurrency(request.getCurrency())
                .setRecurring(PriceCreateParams.Recurring.builder()
                        .setInterval(interval)
                        .build())
                .setProduct(request.getProductId())
                .build();

        Price stripePrice = Price.create(params);
        log.info("Stripe price created: {}", stripePrice.getId());

        return PriceResponse.builder()
                .stripePriceId(stripePrice.getId())
                .unitAmount(stripePrice.getUnitAmount())
                .currency(stripePrice.getCurrency())
                .interval(request.getInterval())
                .productId(request.getProductId())
                .active(stripePrice.getActive())
                .build();
    }
}
