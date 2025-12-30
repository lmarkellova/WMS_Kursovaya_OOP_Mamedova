package com.example.warehouse.controller;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.service.AnalyticsService;
import com.example.warehouse.service.ProductStockAverage;
import com.example.warehouse.service.WarehouseLack;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/warehouses/highest-stock")
    public List<Warehouse> getWarehousesWithHighestStock() {
        return analyticsService.getWarehousesWithHighestStock();
    }

    @GetMapping("/products/lowest-stock")
    public List<Product> getProductsWithLowestStock() {
        return analyticsService.getProductsWithLowestStock();
    }

    @GetMapping("/orders/highest-total")
    public List<Order> getOrdersWithHighestTotalAmount() {
        return analyticsService.getOrdersWithHighestTotalAmount();
    }

    @GetMapping("/warehouses/average-lack")
    public List<WarehouseLack> getWarehousesWithAverageLack() {
        return analyticsService.getWarehousesWithAverageLack();
    }

    @GetMapping("/products/average-stock-last-quarter")
    public List<ProductStockAverage> getAverageStockByProductLastQuarter() {
        return analyticsService.getAverageStockByProductLastQuarter();
    }
}
