package com.example.warehouse.controller;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.service.InventoryService;
import com.example.warehouse.service.ProductService;
import com.example.warehouse.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Inventory inventory) {
        try {
            if (inventory.getProduct() == null || inventory.getProduct().getProductId() == null) {
                return ResponseEntity.badRequest().body("Product is required");
            }
            if (inventory.getWarehouse() == null || inventory.getWarehouse().getId() == null) {
                return ResponseEntity.badRequest().body("Warehouse is required");
            }

            String productId = inventory.getProduct().getProductId();
            String warehouseId = inventory.getWarehouse().getId();

            try {
                Product existingProduct = productService.getProductById(productId);
                inventory.setProduct(existingProduct);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body("Product with ID " + productId + " not found");
            }

            try {
                Warehouse existingWarehouse = warehouseService.getWarehouseById(warehouseId);
                inventory.setWarehouse(existingWarehouse);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body("Warehouse with ID " + warehouseId + " not found");
            }

            Inventory created = inventoryService.createInventory(inventory);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create inventory: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Inventory>> getAll() {
        try {
            List<Inventory> items = inventoryService.getAllInventory();
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        try {
            Inventory item = inventoryService.getInventoryById(id);
            return ResponseEntity.ok(item);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Inventory>> searchByName(@RequestParam String name) {
        try {
            List<Inventory> items = inventoryService.searchByName(name);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Inventory inventory) {
        try {
            if (inventory.getProduct() != null && inventory.getProduct().getProductId() != null) {
                Product existingProduct = productService.getProductById(inventory.getProduct().getProductId());
                inventory.setProduct(existingProduct);
            }
            if (inventory.getWarehouse() != null && inventory.getWarehouse().getId() != null) {
                Warehouse existingWarehouse = warehouseService.getWarehouseById(inventory.getWarehouse().getId());
                inventory.setWarehouse(existingWarehouse);
            }
            Inventory updated = inventoryService.updateInventory(id, inventory);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update inventory: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        try {
            inventoryService.deleteInventory(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete inventory: " + e.getMessage());
        }
    }
}
