package com.example.warehouse.repository;

import com.example.warehouse.entity.WarehouseSnapshot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseSnapshotRepository extends JpaRepository<WarehouseSnapshot, String> {
    boolean existsByWarehouse_IdAndSnapshotTime(String warehouseId, LocalDateTime snapshotTime);

    Optional<WarehouseSnapshot> findTopByWarehouse_IdOrderBySnapshotTimeDesc(String warehouseId);
    List<WarehouseSnapshot> findByWarehouse_IdOrderBySnapshotTimeDesc(String warehouseId, Pageable pageable);
    List<WarehouseSnapshot> findBySnapshotTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    long deleteByWarehouse_Id(String warehouseId);
}
