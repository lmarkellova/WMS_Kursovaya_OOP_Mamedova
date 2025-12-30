package com.example.warehouse.service;

import com.example.warehouse.entity.Product;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.OrderItemRepository;
import com.example.warehouse.repository.ProductRepository;
import com.example.warehouse.repository.ProductStockSnapshotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductStockSnapshotRepository productStockSnapshotRepository;

    @Override
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));
    }

    @Override
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public Product updateProduct(String id, Product product) {
        Product existing = getProductById(id);
        if (product.getName() != null) {
            existing.setName(product.getName());
        }
        if (product.getCategory() != null) {
            existing.setCategory(product.getCategory());
        }
        if (product.getUnitPrice() != null) {
            existing.setUnitPrice(product.getUnitPrice());
        }
        if (product.getStockQuantity() != null) {
            existing.setStockQuantity(product.getStockQuantity());
        }
        if (product.getStatus() != null) {
            existing.setStatus(product.getStatus());
        }
        return productRepository.save(existing);
    }

    @Override
    public void deleteProduct(String id) {
        long inventoryCount = inventoryRepository.countByProduct_ProductId(id);
        long orderItemCount = orderItemRepository.countByProduct_ProductId(id);
        if (inventoryCount > 0 || orderItemCount > 0) {
            StringBuilder message = new StringBuilder("Нельзя удалить товар: ");
            if (inventoryCount > 0) {
                message.append("есть записи инвентаря (").append(inventoryCount).append(")");
            }
            if (orderItemCount > 0) {
                if (inventoryCount > 0) {
                    message.append(", ");
                }
                message.append("есть позиции в заказах (").append(orderItemCount).append(")");
            }
            message.append(". Удалите связанные записи перед удалением товара.");
            throw new IllegalStateException(message.toString());
        }
        productStockSnapshotRepository.deleteByProduct_ProductId(id);
        productRepository.deleteById(id);
    }
}
