package com.example.warehouse.service;

import com.example.warehouse.entity.Shipment;

import java.util.List;

public interface ShipmentService {
    Shipment createShipment(Shipment shipment);

    List<Shipment> getAllShipments();

    Shipment getShipmentById(String id);

    Shipment updateShipment(String id, Shipment shipment);

    void deleteShipment(String id);
}
