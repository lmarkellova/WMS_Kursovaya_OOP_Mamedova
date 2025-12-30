package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Shipment;
import com.example.warehouse.entity.ShipmentStatus;
import com.example.warehouse.service.OrderService;
import com.example.warehouse.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/shipments")
public class WebShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String listShipments(Model model) {
        List<Shipment> shipments = shipmentService.getAllShipments();
        model.addAttribute("shipments", shipments);
        return "shipments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("shipment", new Shipment());
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", ShipmentStatus.values());
        model.addAttribute("isEdit", false);
        return "shipments/form";
    }

    @PostMapping
    public String createShipment(@ModelAttribute Shipment shipment,
                                 RedirectAttributes redirectAttributes) {
        try {
            shipmentService.createShipment(shipment);
            redirectAttributes.addFlashAttribute("success", "Отгрузка создана");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/shipments";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            Shipment shipment = shipmentService.getShipmentById(id);
            List<Order> orders = orderService.getAllOrders();
            model.addAttribute("shipment", shipment);
            model.addAttribute("orders", orders);
            model.addAttribute("statuses", ShipmentStatus.values());
            model.addAttribute("isEdit", true);
            return "shipments/form";
        } catch (RuntimeException e) {
            return "redirect:/shipments";
        }
    }

    @PostMapping("/update/{id}")
    public String updateShipment(@PathVariable String id,
                                 @ModelAttribute Shipment shipment,
                                 RedirectAttributes redirectAttributes) {
        try {
            shipmentService.updateShipment(id, shipment);
            redirectAttributes.addFlashAttribute("success", "Отгрузка обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/shipments";
    }

    @GetMapping("/delete/{id}")
    public String deleteShipment(@PathVariable String id,
                                 RedirectAttributes redirectAttributes) {
        try {
            shipmentService.deleteShipment(id);
            redirectAttributes.addFlashAttribute("success", "Отгрузка удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/shipments";
    }
}
