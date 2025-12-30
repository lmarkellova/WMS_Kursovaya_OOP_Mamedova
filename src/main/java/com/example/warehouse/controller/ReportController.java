//КОНТРОЛЛЕР (КЛАСС - ОБРАБОТЧИК ЗАПРОСОВ)
package com.example.warehouse.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController //обработчик
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. Все товары со складами
    @GetMapping("/inventory-with-warehouses")
    public List<Map<String, Object>> getInventoryWithWarehouses() {
        String sql = """
            SELECT 
                i.inventory_id as inventoryId,
                p.product_id as productId,
                p.name as productName,
                p.category as category,
                i.quantity,
                w.warehouse_id as warehouseId,
                w.location,
                w.capacity
            FROM inventory i
            JOIN products p ON i.product_id = p.product_id
            JOIN warehouses w ON i.warehouse_id = w.warehouse_id
            ORDER BY w.location, p.name
            """;
        return jdbcTemplate.queryForList(sql);
    }
    // 2. Склады с товарами
    @GetMapping("/warehouses-with-inventory")
    public List<Map<String, Object>> getWarehousesWithInventory() {
        // Сначала получаем все склады
        String warehouseSql = "SELECT * FROM warehouses ORDER BY location";
        List<Map<String, Object>> warehouses = jdbcTemplate.queryForList(warehouseSql);

        // Для каждого склада получаем его товары
        for (Map<String, Object> warehouse : warehouses) {
            String warehouseId = (String) warehouse.get("warehouse_id");
            String inventorySql = """
                SELECT i.inventory_id as inventoryId, p.product_id as productId, p.name as productName, i.quantity
                FROM inventory i
                JOIN products p ON i.product_id = p.product_id
                WHERE warehouse_id = ? 
                ORDER BY p.name
                """;
            List<Map<String, Object>> inventory = jdbcTemplate.queryForList(inventorySql, warehouseId);
            warehouse.put("inventory", inventory); // добавляем товары в склад
        }
        return warehouses;
    }

    //3.Средняя нехватка товара на складе в зависимости от запасов
    @GetMapping("/average-shortage-by-warehouse")
    public List<Map<String, Object>> getAverageShortageByWarehouse() {
        String sql = """
            SELECT
                w.warehouse_id as warehouseId,
                w.location,
                GREATEST(COALESCE(w.capacity, 0) - COALESCE(SUM(i.quantity), 0), 0) as averageShortage
            FROM warehouses w
            LEFT JOIN inventory i ON w.warehouse_id = i.warehouse_id
            GROUP BY w.warehouse_id, w.location, w.capacity
            ORDER BY w.location
            """;
        return jdbcTemplate.queryForList(sql);
    }

    // 4. Склады для каждого товара, отсортированные по количеству
    @GetMapping("/products-with-warehouses")
    public List<Map<String, Object>> getProductsWithWarehouses() {
        String sql = """
            SELECT
                p.product_id as productId,
                p.name as productName,
                w.warehouse_id as warehouseId,
                w.location,
                i.quantity
            FROM products p
            JOIN inventory i ON i.product_id = p.product_id
            JOIN warehouses w ON i.warehouse_id = w.warehouse_id
            ORDER BY p.name, i.quantity DESC
            """;
        return jdbcTemplate.queryForList(sql);
    }
}
