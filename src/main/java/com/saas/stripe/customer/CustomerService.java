package com.saas.stripe.customer;

import com.saas.stripe.common.exception.ResourceNotFoundException;
import com.saas.stripe.customer.dto.CreateCustomerRequest;
import com.saas.stripe.customer.dto.CustomerResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.param.CustomerCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) throws StripeException {
        log.info("Creating Stripe customer for email: {}", request.getEmail());

        // Create customer on Stripe
        CustomerCreateParams params = CustomerCreateParams.builder()
                .setEmail(request.getEmail())
                .setName(request.getName())
                .setPhone(request.getPhone())
                .build();

        Customer stripeCustomer = Customer.create(params);
        log.info("Stripe customer created: {}", stripeCustomer.getId());

        // Persist locally
        CustomerEntity entity = CustomerEntity.builder()
                .stripeCustomerId(stripeCustomer.getId())
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .build();

        entity = customerRepository.save(entity);
        log.info("Customer persisted locally with id: {}", entity.getId());

        return mapToResponse(entity);
    }

    public CustomerResponse getCustomer(Long id) {
        CustomerEntity entity = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return mapToResponse(entity);
    }

    public CustomerResponse getCustomerByStripeId(String stripeCustomerId) {
        CustomerEntity entity = customerRepository.findByStripeCustomerId(stripeCustomerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", stripeCustomerId));
        return mapToResponse(entity);
    }

    public CustomerEntity getCustomerEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private CustomerResponse mapToResponse(CustomerEntity entity) {
        return CustomerResponse.builder()
                .id(entity.getId())
                .stripeCustomerId(entity.getStripeCustomerId())
                .email(entity.getEmail())
                .name(entity.getName())
                .phone(entity.getPhone())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
