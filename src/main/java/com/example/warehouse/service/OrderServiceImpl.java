package com.example.warehouse.service;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.OrderItem;
import com.example.warehouse.entity.Product;
import com.example.warehouse.repository.OrderRepository;
import com.example.warehouse.repository.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Override
    public Order createOrder(Order order) {
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        if (order.getItems() == null) {
            order.setItems(new ArrayList<>());
        }
        return orderRepository.save(order);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Order getOrderById(String id) {
        return orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));
    }

    @Override
    public Order updateOrder(String id, Order order) {
        Order existing = getOrderById(id);
        if (order.getOrderNumber() != null) {
            existing.setOrderNumber(order.getOrderNumber());
        }
        if (order.getCreatedAt() != null) {
            existing.setCreatedAt(order.getCreatedAt());
        }
        return orderRepository.save(existing);
    }

    @Override
    public void deleteOrder(String id) {
        shipmentRepository.deleteByOrder_Id(id);
        orderRepository.deleteById(id);
    }

    @Override
    public List<OrderSummary> getOrdersWithTotals() {
        List<Order> orders = orderRepository.findAllWithItems();
        List<OrderSummary> summaries = new ArrayList<>();
        for (Order order : orders) {
            summaries.add(buildSummary(order));
        }
        summaries.sort(Comparator.comparing(OrderSummary::getTotal).reversed());
        return summaries;
    }

    @Override
    public OrderSummary getOrderSummary(String id) {
        return buildSummary(getOrderById(id));
    }

    @Override
    public OrderItem addItem(String orderId, String productId, Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Количество должно быть >= 0");
        }
        Order order = getOrderById(orderId);
        Product product = productService.getProductById(productId);
        OrderItem item = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(quantity)
                .build();
        if (order.getItems() == null) {
            order.setItems(new ArrayList<>());
        }
        order.getItems().add(item);
        orderRepository.save(order);
        return item;
    }

    @Override
    public void removeItem(String orderId, String itemId) {
        Order order = getOrderById(orderId);
        if (order.getItems() == null) {
            return;
        }
        boolean removed = order.getItems().removeIf(item -> itemId.equals(item.getId()));
        if (removed) {
            orderRepository.save(order);
        }
    }

    private OrderSummary buildSummary(Order order) {
        int positionCount = order.getItems() != null ? order.getItems().size() : 0;
        return new OrderSummary(order, order.getTotalAmount(), positionCount);
    }
}
