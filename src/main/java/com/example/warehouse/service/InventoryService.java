package com.example.warehouse.service;

import com.example.warehouse.entity.Inventory;

import java.util.List;

public interface InventoryService {
    Inventory createInventory(Inventory inventory);

    List<Inventory> getAllInventory();

    Inventory getInventoryById(String id);

    List<Inventory> searchByName(String name);

    List<Inventory> getInventoryByProductId(String productId);

    Inventory updateInventory(String id, Inventory inventory);

    void deleteInventory(String id);
}
