package com.example.warehouse.repository;

import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    List<Product> findByNameContainingIgnoreCase(String name); //поиск по названию

}
