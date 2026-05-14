package com.example.order_management_service.service;

import com.example.order_management_service.dto.CreateOrderRequest;
import com.example.order_management_service.dto.OrderResponse;
import com.example.order_management_service.exception.InvalidOrderStatusTransitionException;
import com.example.order_management_service.exception.OrderNotFoundException;
import com.example.order_management_service.model.Order;
import com.example.order_management_service.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final ConcurrentMap<String, Order> orderStore = new ConcurrentHashMap<>();

    public OrderResponse createOrder(CreateOrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId, request.getCustomerName(), request.getAmount(), OrderStatus.NEW);
        orderStore.put(orderId, order);
        return mapToResponse(order);
    }

    public OrderResponse getOrderById(String orderId) {
        return mapToResponse(findOrder(orderId));
    }

    public OrderResponse updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = findOrder(orderId);
        validateTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        orderStore.put(orderId, order);
        return mapToResponse(order);
    }

    public List<OrderResponse> getAllOrders() {
        return orderStore.values()
                .stream()
                .map(this::mapToResponse)
                .sorted(Comparator.comparing(OrderResponse::getOrderId))
                .collect(Collectors.toList());
    }

    private Order findOrder(String orderId) {
        Order order = orderStore.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        return order;
    }

    private void validateTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == OrderStatus.NEW && newStatus == OrderStatus.PROCESSING) {
            return;
        }
        if (currentStatus == OrderStatus.PROCESSING && newStatus == OrderStatus.COMPLETED) {
            return;
        }
        throw new InvalidOrderStatusTransitionException(
                "Invalid status transition from " + currentStatus + " to " + newStatus
        );
    }

    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerName(),
                order.getAmount(),
                order.getStatus()
        );
    }
}
