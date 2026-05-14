package com.example.order_management_service.service;

import com.example.order_management_service.dto.CreateOrderRequest;
import com.example.order_management_service.dto.OrderResponse;
import com.example.order_management_service.exception.InvalidOrderStatusTransitionException;
import com.example.order_management_service.model.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    private final OrderService orderService = new OrderService();

    @Test
    void createOrderShouldInitializeNewStatus() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("Alice");
        request.setAmount(250.0);

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response.getOrderId());
        assertEquals("Alice", response.getCustomerName());
        assertEquals(Double.valueOf(250.0), response.getAmount());
        assertEquals(OrderStatus.NEW, response.getStatus());
    }

    @Test
    void updateOrderStatusShouldRejectInvalidTransition() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("Bob");
        request.setAmount(400.0);

        OrderResponse response = orderService.createOrder(request);

        assertThrows(
                InvalidOrderStatusTransitionException.class,
                () -> orderService.updateOrderStatus(response.getOrderId(), OrderStatus.COMPLETED)
        );
    }
}
