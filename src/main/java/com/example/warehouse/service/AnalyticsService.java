package com.example.warehouse.service;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.OrderRepository;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.ProductStockSnapshotRepository;
import com.example.warehouse.repository.WarehouseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductStockSnapshotRepository productStockSnapshotRepository;

    public List<Warehouse> getWarehousesWithHighestStock() { //склады с наиб заполненностью
        List<Warehouse> warehouses = warehouseRepository.findAll();
        int maxStock = warehouses.stream()
                .mapToInt(Warehouse::getCurrentStockLevel)
                .max()
                .orElse(0);
        return warehouses.stream()
                .filter(w -> w.getCurrentStockLevel() == maxStock)
                .toList();
    }

    public List<Warehouse> getTopWarehousesByStock(int limit) { //топ складов по заполненности
        if (limit <= 0) {
            return List.of();
        }
        return warehouseRepository.findAll().stream()
                .sorted(Comparator.comparingInt(Warehouse::getCurrentStockLevel).reversed())
                .limit(limit)
                .toList();
    }

    public List<Product> getProductsWithLowestStock() { // товары с наименьшими остатками
        List<Product> products = productRepository.findAll();
        int minStock = products.stream()
                .mapToInt(this::safeStock)
                .min()
                .orElse(0);
        return products.stream()
                .filter(product -> safeStock(product) == minStock)
                .toList();
    }

    public List<Product> getLowStockProducts(int limit) { //топ складов с ним остатками
        if (limit <= 0) {
            return List.of();
        }
        List<Product> sorted = productRepository.findAll().stream()
                .sorted(Comparator.comparingInt(this::safeStock))
                .toList();
        Map<String, Product> unique = new LinkedHashMap<>();
        for (Product product : sorted) {
            String key = buildProductKey(product);
            unique.putIfAbsent(key, product);
            if (unique.size() >= limit) {
                break;
            }
        }
        return List.copyOf(unique.values());
    }

    public List<Order> getOrdersWithHighestTotalAmount() { //заказы с наиб суммами
        List<Order> orders = orderRepository.findAllWithItems();
        BigDecimal maxAmount = orders.stream()
                .map(Order::getTotalAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        return orders.stream()
                .filter(order -> order.getTotalAmount().compareTo(maxAmount) == 0)
                .toList();
    }

    public List<Order> getTopOrdersByTotal(int limit) { //топ 3 заказов с наиб суммами
        if (limit <= 0) {
            return List.of();
        }
        return orderRepository.findAllWithItems().stream()
                .sorted(Comparator.comparing(Order::getTotalAmount).reversed())
                .limit(limit)
                .toList();
    }

    public List<ProductStockAverage> getAverageStockByProductLastQuarter() { //средний остаток товаров за квартал
        LocalDateTime fromTime = LocalDateTime.now().minusMonths(3);
        List<Object[]> rows = productStockSnapshotRepository.averageStockByProductSince(fromTime);
        return rows.stream()
                .map(row -> new ProductStockAverage(
                        (String) row[0],
                        (String) row[1],
                        row[2] instanceof Number ? ((Number) row[2]).doubleValue() : 0.0
                ))
                .toList();
    }

    public List<ProductStockAverage> getAverageStockByProductLastQuarter(int limit) {  //топ 3 товара с остатками за квартал
        if (limit <= 0) {
            return List.of();
        }
        return getAverageStockByProductLastQuarter().stream()
                .sorted(Comparator.comparingDouble(ProductStockAverage::averageQuantity).reversed())
                .limit(limit)
                .toList();
    }

    public List<WarehouseLack> getWarehousesWithAverageLack() { //средний дефицит
        List<Warehouse> warehouses = warehouseRepository.findAll();
        Map<String, Integer> usedByWarehouse = getUsedCapacityByWarehouse();
        return warehouses.stream()
                .map(warehouse -> new WarehouseLack(
                        warehouse,
                        calculateCapacityShortage(warehouse, usedByWarehouse)
                ))
                .toList();
    }

    public Map<String, Double> getAverageShortageByWarehouse() {
        return getWarehousesWithAverageLack().stream()
                .collect(Collectors.toMap(
                        lack -> lack.warehouse().getId(),
                        WarehouseLack::averageLack
                ));
    }

    public Map<String, Integer> getUsedCapacityByWarehouse() { //заполненность склада
        Map<String, Integer> result = new HashMap<>();
        List<Object[]> rows = inventoryRepository.sumQuantityByWarehouse();
        for (Object[] row : rows) {
            String warehouseId = (String) row[0];
            int total = 0;
            if (row[1] instanceof Number) {
                total = ((Number) row[1]).intValue();
            }
            result.put(warehouseId, total);
        }
        return result;
    }

    private int safeStock(Product product) { //колво товара
        return product != null && product.getStockQuantity() != null ? product.getStockQuantity() : 0;
    }

    private double calculateCapacityShortage(Warehouse warehouse, Map<String, Integer> usedByWarehouse) { //расчет свободного места
        if (warehouse == null || warehouse.getId() == null) {
            return 0.0;
        }
        Integer capacity = warehouse.getCapacity();
        if (capacity == null) {
            return 0.0;
        }
        int used = usedByWarehouse.getOrDefault(warehouse.getId(), 0);
        int shortage = Math.max(capacity - used, 0);
        return shortage;
    }

    private String buildProductKey(Product product) {
        if (product == null) {
            return "";
        }
        String name = normalize(product.getName());
        String category = normalize(product.getCategory());
        if (!name.isEmpty()) {
            return name + "|" + category;
        }
        String id = product.getProductId();
        return id != null ? id : "";
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
