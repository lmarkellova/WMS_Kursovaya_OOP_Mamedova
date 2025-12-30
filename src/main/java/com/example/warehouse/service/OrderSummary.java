package com.example.warehouse.service;

import com.example.warehouse.entity.Order;

import java.math.BigDecimal;

public class OrderSummary {
    private final Order order;
    private final BigDecimal total;
    private final int positionCount;

    public OrderSummary(Order order, BigDecimal total, int positionCount) {
        this.order = order;
        this.total = total;
        this.positionCount = positionCount;
    }

    public Order getOrder() {
        return order;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public int getPositionCount() {
        return positionCount;
    }
}
