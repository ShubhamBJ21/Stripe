package com.saas.stripe.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByStripeCustomerId(String stripeCustomerId);

    Optional<CustomerEntity> findByEmail(String email);
}
