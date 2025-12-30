package com.example.warehouse.service;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.ProductStockSnapshot;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.ProductStockSnapshotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductStockSnapshotService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductStockSnapshotRepository snapshotRepository;

    @Scheduled(cron = "0 * * * * *")
    public void scheduledSnapshots() {
        captureSnapshots(LocalDateTime.now());
    }

    @Transactional
    public void captureSnapshotsNow() {
        captureSnapshots(LocalDateTime.now());
    }

    @Transactional
    public void captureSnapshots(LocalDateTime snapshotTime) {
        LocalDateTime normalizedTime = snapshotTime.truncatedTo(ChronoUnit.MINUTES);
        List<Inventory> inventoryItems = inventoryRepository.findAll();
        Map<String, SnapshotSeed> grouped = new HashMap<>();
        for (Inventory item : inventoryItems) {
            if (item.getProduct() == null || item.getWarehouse() == null) {
                continue;
            }
            String productId = item.getProduct().getProductId();
            String warehouseId = item.getWarehouse().getId();
            if (productId == null || warehouseId == null) {
                continue;
            }
            String key = productId + "|" + warehouseId;
            SnapshotSeed seed = grouped.computeIfAbsent(
                    key,
                    k -> new SnapshotSeed(item.getProduct(), item.getWarehouse())
            );
            seed.addQuantity(item.getQuantity());
        }

        for (SnapshotSeed seed : grouped.values()) {
            String productId = seed.product.getProductId();
            String warehouseId = seed.warehouse.getId();
            if (snapshotRepository.existsByProduct_ProductIdAndWarehouse_IdAndSnapshotTime(
                    productId, warehouseId, normalizedTime)) {
                continue;
            }
            ProductStockSnapshot snapshot = ProductStockSnapshot.builder()
                    .product(seed.product)
                    .warehouse(seed.warehouse)
                    .quantity(seed.quantity)
                    .snapshotTime(normalizedTime)
                    .build();
            snapshotRepository.save(snapshot);
        }
    }

    private static final class SnapshotSeed {
        private final Product product;
        private final Warehouse warehouse;
        private int quantity;

        private SnapshotSeed(Product product, Warehouse warehouse) {
            this.product = product;
            this.warehouse = warehouse;
        }

        private void addQuantity(Integer value) {
            if (value != null) {
                quantity += value;
            }
        }
    }
}
