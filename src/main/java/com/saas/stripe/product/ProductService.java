package com.saas.stripe.product;

import com.saas.stripe.product.dto.CreateProductRequest;
import com.saas.stripe.product.dto.ProductResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Product;
import com.stripe.param.ProductCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) throws StripeException {
        log.info("Creating Stripe product: {}", request.getName());

        ProductCreateParams params = ProductCreateParams.builder()
                .setName(request.getName())
                .setDescription(request.getDescription())
                .build();

        Product stripeProduct = Product.create(params);
        log.info("Stripe product created: {}", stripeProduct.getId());

        ProductEntity entity = ProductEntity.builder()
                .stripeProductId(stripeProduct.getId())
                .name(request.getName())
                .description(request.getDescription())
                .active(true)
                .build();

        entity = productRepository.save(entity);
        log.info("Product persisted locally with id: {}", entity.getId());

        return mapToResponse(entity);
    }

    private ProductResponse mapToResponse(ProductEntity entity) {
        return ProductResponse.builder()
                .id(entity.getId())
                .stripeProductId(entity.getStripeProductId())
                .name(entity.getName())
                .description(entity.getDescription())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
