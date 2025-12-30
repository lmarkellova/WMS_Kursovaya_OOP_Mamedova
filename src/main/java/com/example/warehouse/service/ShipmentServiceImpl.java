package com.example.warehouse.service;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Shipment;
import com.example.warehouse.repository.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ShipmentServiceImpl implements ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private OrderService orderService;

    @Override
    public Shipment createShipment(Shipment shipment) {
        Shipment prepared = prepareShipment(shipment);
        return shipmentRepository.save(prepared);
    }

    @Override
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    @Override
    public Shipment getShipmentById(String id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Отгрузка не найдена"));
    }

    @Override
    public Shipment updateShipment(String id, Shipment shipment) {
        Shipment existing = getShipmentById(id);
        if (shipment.getOrder() != null && shipment.getOrder().getId() != null) {
            Order order = orderService.getOrderById(shipment.getOrder().getId());
            existing.setOrder(order);
        }
        if (shipment.getShipmentDate() != null) {
            existing.setShipmentDate(shipment.getShipmentDate());
        }
        if (shipment.getShipmentStatus() != null) {
            existing.setShipmentStatus(shipment.getShipmentStatus());
        }
        if (shipment.getShipmentQuantity() != null) {
            existing.setShipmentQuantity(shipment.getShipmentQuantity());
        }
        return shipmentRepository.save(existing);
    }

    @Override
    public void deleteShipment(String id) {
        shipmentRepository.deleteById(id);
    }

    private Shipment prepareShipment(Shipment shipment) {
        if (shipment.getOrder() == null || shipment.getOrder().getId() == null) {
            throw new IllegalArgumentException("Order is required");
        }
        Order order = orderService.getOrderById(shipment.getOrder().getId());
        shipment.setOrder(order);
        if (shipment.getShipmentDate() == null) {
            shipment.setShipmentDate(LocalDateTime.now());
        }
        return shipment;
    }
}
