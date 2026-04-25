package com.saas.stripe.order;

import com.saas.stripe.common.exception.ResourceNotFoundException;
import com.saas.stripe.order.dto.CreateOrderRequest;
import com.saas.stripe.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}, amount: {}", request.getCustomerId(), request.getAmount());

        OrderEntity entity = OrderEntity.builder()
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .description(request.getDescription())
                .status("CREATED")
                .build();

        entity = orderRepository.save(entity);
        log.info("Order created with id: {}", entity.getId());

        return mapToResponse(entity);
    }

    public OrderResponse getOrder(Long id) {
        OrderEntity entity = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        return mapToResponse(entity);
    }

    @Transactional
    public void updateOrderStatus(Long id, String status) {
        OrderEntity entity = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        entity.setStatus(status);
        orderRepository.save(entity);
        log.info("Order {} status updated to: {}", id, status);
    }

    private OrderResponse mapToResponse(OrderEntity entity) {
        return OrderResponse.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(entity.getStatus())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
