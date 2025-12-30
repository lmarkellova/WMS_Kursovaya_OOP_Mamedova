package com.example.warehouse.service;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service //бизнес-сервис
@Transactional //готовый объект InventoryRepository
public class InventoryServiceImpl implements InventoryService {
    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private WarehouseSnapshotService snapshotService;

    @Autowired
    private ProductStockSnapshotService productSnapshotService;

    @Override
    public Inventory createInventory(Inventory inventory) {
        ensureCapacityForCreate(inventory);
        Inventory saved = inventoryRepository.save(inventory);
        snapshotService.captureSnapshotsNow();
        productSnapshotService.captureSnapshotsNow();
        return saved;
    }
    @Override
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }
    @Override
    public Inventory getInventoryById(String id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден")); //если товара нет - исключение
    }
    @Override
    public List<Inventory> searchByName(String name) {
        return inventoryRepository.findByProduct_NameContainingIgnoreCase(name);
    }

    @Override
    public List<Inventory> getInventoryByProductId(String productId) {
        return inventoryRepository.findByProduct_ProductIdAndWarehouseIsNotNullOrderByQuantityDesc(productId);
    }

    @Override
    public Inventory updateInventory(String id, Inventory inventory) {
        Inventory existing = getInventoryById(id);
        ensureCapacityForUpdate(existing, inventory);
        if (inventory.getProduct() != null) {
            existing.setProduct(inventory.getProduct());
        }
        if (inventory.getQuantity() != null) {
            existing.setQuantity(inventory.getQuantity());
        }
        existing.setWarehouse(inventory.getWarehouse());
        Inventory saved = inventoryRepository.save(existing);
        snapshotService.captureSnapshotsNow();
        productSnapshotService.captureSnapshotsNow();
        return saved;
    }
    @Override
    public void deleteInventory(String id) {
        inventoryRepository.deleteById(id);
        snapshotService.captureSnapshotsNow();
        productSnapshotService.captureSnapshotsNow();
    }

    private void ensureCapacityForCreate(Inventory inventory) {
        Warehouse warehouse = inventory != null ? inventory.getWarehouse() : null;
        if (warehouse == null || warehouse.getCapacity() == null) {
            return;
        }
        int currentTotal = safeTotal(warehouse.getId());
        int newQuantity = safeQuantity(inventory.getQuantity());
        int newTotal = currentTotal + newQuantity;
        int capacity = warehouse.getCapacity();
        if (newTotal > capacity) {
            throw new IllegalStateException(
                    "Недостаточно места на складе: вместимость " + capacity + ", будет занято " + newTotal + "."
            );
        }
    }

    private void ensureCapacityForUpdate(Inventory existing, Inventory update) {
        if (existing == null || update == null) {
            return;
        }
        Warehouse targetWarehouse = update.getWarehouse();
        if (targetWarehouse == null || targetWarehouse.getCapacity() == null) {
            return;
        }

        Integer targetQuantity = update.getQuantity();
        if (targetQuantity == null) {
            targetQuantity = existing.getQuantity();
        }

        int currentTotal = safeTotal(targetWarehouse.getId());
        if (existing.getWarehouse() != null
                && targetWarehouse.getId().equals(existing.getWarehouse().getId())) {
            currentTotal -= safeQuantity(existing.getQuantity());
        }

        int newTotal = currentTotal + safeQuantity(targetQuantity);
        int capacity = targetWarehouse.getCapacity();
        if (newTotal > capacity) {
            throw new IllegalStateException(
                    "Недостаточно места на складе: вместимость " + capacity + ", будет занято " + newTotal + "."
            );
        }
    }

    private int safeQuantity(Integer quantity) {
        return quantity == null ? 0 : quantity;
    }

    private int safeTotal(String warehouseId) {
        Long total = inventoryRepository.sumQuantityByWarehouseId(warehouseId);
        return total == null ? 0 : Math.toIntExact(total);
    }
}
