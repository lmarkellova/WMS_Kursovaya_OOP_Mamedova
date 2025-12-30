package com.example.warehouse.service;

import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.ProductStockSnapshotRepository;
import com.example.warehouse.repository.WarehouseRepository;
import com.example.warehouse.repository.WarehouseSnapshotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class WarehouseServiceImpl implements WarehouseService {
    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseSnapshotRepository warehouseSnapshotRepository;

    @Autowired
    private ProductStockSnapshotRepository productStockSnapshotRepository;

    @Override
    public Warehouse createWarehouse(Warehouse warehouse) {
        return warehouseRepository.save(warehouse);
    }
    @Override
    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }
    @Override
    public Warehouse getWarehouseById(String id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Склад не найден"));
    }
    @Override
    public List<Warehouse> searchByLocation(String location) {
        return warehouseRepository.findByLocationContainingIgnoreCase(location);
    }
    @Override
    public Warehouse updateWarehouse(String id, Warehouse warehouse) {
        Warehouse existing = getWarehouseById(id);
        if (warehouse.getLocation() != null) {
            existing.setLocation(warehouse.getLocation());
        }
        if (warehouse.getCapacity() != null) {
            existing.setCapacity(warehouse.getCapacity());
        }
        return warehouseRepository.save(existing);
    }
    @Override
    public void deleteWarehouse(String id) {
        productStockSnapshotRepository.deleteByWarehouse_Id(id);
        warehouseSnapshotRepository.deleteByWarehouse_Id(id);
        inventoryRepository.deleteByWarehouse_Id(id);
        warehouseRepository.deleteById(id);
    }

    @Override
    public Map<String, Double> getAverageShortageByWarehouse() {
        Map<String, Double> result = new HashMap<>();
        Map<String, Integer> usedByWarehouse = new HashMap<>();
        for (Object[] row : inventoryRepository.sumQuantityByWarehouse()) {
            String warehouseId = (String) row[0];
            int total = 0;
            if (row[1] instanceof Number) {
                total = ((Number) row[1]).intValue();
            }
            usedByWarehouse.put(warehouseId, total);
        }

        List<Warehouse> warehouses = warehouseRepository.findAll();
        for (Warehouse warehouse : warehouses) {
            Integer capacity = warehouse.getCapacity();
            if (capacity == null) {
                result.put(warehouse.getId(), 0.0);
                continue;
            }
            int used = usedByWarehouse.getOrDefault(warehouse.getId(), 0);
            int shortage = Math.max(capacity - used, 0);
            result.put(warehouse.getId(), (double) shortage);
        }
        return result;
    }
}
