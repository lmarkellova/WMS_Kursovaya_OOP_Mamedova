package com.example.warehouse.repository;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String> {

    List<Inventory> findByProduct_NameContainingIgnoreCase(String productName); //поиск по названию товара
    long countByWarehouse(Warehouse warehouse); //подсчет записей склада
    List<Inventory> findByProduct_ProductIdAndWarehouseIsNotNullOrderByQuantityDesc(String productId); //все места хранения отсортированные по количеству
    long countByProduct_ProductId(String productId); //колво записей товара
    long deleteByWarehouse_Id(String warehouseId); //удалить все записи склада
    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i WHERE i.warehouse.id = :warehouseId")
    Long sumQuantityByWarehouseId(@Param("warehouseId") String warehouseId); //общее кол-во товаров на одном складе
    @Query("SELECT COALESCE(SUM(i.quantity), 0) FROM Inventory i")
    Long sumQuantityAll(); //общее кол-во товаров на всех складах
    @Query("""
            SELECT i.warehouse.id,
                   COALESCE(SUM(i.quantity), 0)
            FROM Inventory i
            WHERE i.warehouse IS NOT NULL
            GROUP BY i.warehouse.id
            """)
    List<Object[]> sumQuantityByWarehouse(); //сумма товаров на одном складе
    @Query("""
            SELECT i.warehouse.id,
                   COALESCE(AVG(
                        CASE
                            WHEN p.stockQuantity IS NULL THEN 0
                            WHEN i.quantity IS NULL THEN p.stockQuantity
                            WHEN p.stockQuantity > i.quantity THEN (p.stockQuantity - i.quantity)
                            ELSE 0
                        END
                   ), 0)
            FROM Inventory i
            JOIN i.product p
            WHERE i.warehouse IS NOT NULL
            GROUP BY i.warehouse.id
            """)
    List<Object[]> averageShortageByWarehouse();
}
