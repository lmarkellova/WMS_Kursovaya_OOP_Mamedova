package com.example.warehouse.repository;

import com.example.warehouse.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    long countByProduct_ProductId(String productId); //сколько раз товар встречается в заказах
}
