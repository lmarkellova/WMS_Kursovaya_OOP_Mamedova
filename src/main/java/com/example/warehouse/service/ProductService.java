package com.example.warehouse.service;

import com.example.warehouse.entity.Product;

import java.util.List;

public interface ProductService {
    Product createProduct(Product product);

    List<Product> getAllProducts();

    Product getProductById(String id);

    List<Product> searchByName(String name);

    Product updateProduct(String id, Product product);

    void deleteProduct(String id);
}
