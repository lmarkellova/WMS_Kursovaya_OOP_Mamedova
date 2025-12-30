package com.example.warehouse.repository;

import com.example.warehouse.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, String> {
    void deleteByOrder_Id(String orderId); //удалить заказ по ID
}
