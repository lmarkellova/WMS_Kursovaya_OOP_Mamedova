package com.example.warehouse.service;

import com.example.warehouse.entity.Warehouse;

import java.util.List;
import java.util.Map;

public interface WarehouseService {
    Warehouse createWarehouse(Warehouse warehouse);

    List<Warehouse> getAllWarehouses();

    Warehouse getWarehouseById(String id);

    List<Warehouse> searchByLocation(String location);

    Warehouse updateWarehouse(String id, Warehouse warehouse);

    void deleteWarehouse(String id);

    Map<String, Double> getAverageShortageByWarehouse();
}
