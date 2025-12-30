package com.example.warehouse.service;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.OrderItem;

import java.util.List;

public interface OrderService {
    Order createOrder(Order order);

    List<Order> getAllOrders();

    Order getOrderById(String id);

    Order updateOrder(String id, Order order);

    void deleteOrder(String id);

    List<OrderSummary> getOrdersWithTotals();

    OrderSummary getOrderSummary(String id);

    OrderItem addItem(String orderId, String productId, Integer quantity);

    void removeItem(String orderId, String itemId);
}
