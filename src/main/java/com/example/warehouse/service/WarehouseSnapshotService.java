package com.example.warehouse.service;

import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.entity.WarehouseSnapshot;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.WarehouseRepository;
import com.example.warehouse.repository.WarehouseSnapshotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class WarehouseSnapshotService {
    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private WarehouseSnapshotRepository snapshotRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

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
        List<Warehouse> warehouses = warehouseRepository.findAll();
        captureSnapshots(warehouses, snapshotTime);
    }

    @Transactional
    public void captureSnapshots(List<Warehouse> warehouses, LocalDateTime snapshotTime) {
        LocalDateTime normalizedTime = snapshotTime.truncatedTo(ChronoUnit.MINUTES);
        for (Warehouse warehouse : warehouses) {
            if (snapshotRepository.existsByWarehouse_IdAndSnapshotTime(warehouse.getId(), normalizedTime)) {
                continue;
            }
            Long totalQuantity = inventoryRepository.sumQuantityByWarehouseId(warehouse.getId());
            int itemCount = (int) inventoryRepository.countByWarehouse(warehouse);
            WarehouseSnapshot snapshot = WarehouseSnapshot.builder()
                    .snapshotTime(normalizedTime)
                    .totalQuantity(totalQuantity == null ? 0 : Math.toIntExact(totalQuantity))
                    .itemCount(itemCount)
                    .warehouse(warehouse)
                    .build();
            try {
                snapshotRepository.save(snapshot);
            } catch (DataIntegrityViolationException e) {
                // Skip duplicates when concurrent snapshot jobs run in the same minute.
            }
        }
    }
}
