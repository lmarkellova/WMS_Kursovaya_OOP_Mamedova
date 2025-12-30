package com.example.warehouse.service;

import com.example.warehouse.entity.Warehouse;

public record WarehouseLack(Warehouse warehouse, double averageLack) {
    @Override
    public String toString() {
        return warehouse.getLocation() + " - нехватка: " + averageLack;
    }
}
