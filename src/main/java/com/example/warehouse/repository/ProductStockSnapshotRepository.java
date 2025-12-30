package com.example.warehouse.repository;

import com.example.warehouse.entity.ProductStockSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductStockSnapshotRepository extends JpaRepository<ProductStockSnapshot, String> {
    boolean existsByProduct_ProductIdAndWarehouse_IdAndSnapshotTime(String productId,
                                                                    String warehouseId,
                                                                    LocalDateTime snapshotTime);

    long deleteByProduct_ProductId(String productId);
    long deleteByWarehouse_Id(String warehouseId);
    @Query("""
            SELECT p.productId,
                   p.name,
                   COALESCE(AVG(s.quantity), 0)
            FROM Product p
            LEFT JOIN ProductStockSnapshot s
                ON s.product = p AND s.snapshotTime >= :fromTime
            GROUP BY p.productId, p.name
            ORDER BY p.name
            """)
    List<Object[]> averageStockByProductSince(@Param("fromTime") LocalDateTime fromTime);
}
