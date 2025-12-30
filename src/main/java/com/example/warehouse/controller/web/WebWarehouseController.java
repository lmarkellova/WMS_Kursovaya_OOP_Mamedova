package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.service.AnalyticsService;
import com.example.warehouse.service.WarehouseForecastService;
import com.example.warehouse.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/warehouses")
public class WebWarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private WarehouseForecastService warehouseForecastService;

    @GetMapping
    public String listWarehouses(Model model) {
        List<Warehouse> warehouses = warehouseService.getAllWarehouses();
        model.addAttribute("warehouses", warehouses);
        model.addAttribute("warehouseAnalytics", warehouseForecastService.buildOverallSummary(warehouses));
        model.addAttribute("avgShortageByWarehouse", analyticsService.getAverageShortageByWarehouse());
        model.addAttribute("usedCapacityByWarehouse", analyticsService.getUsedCapacityByWarehouse());
        return "warehouses/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("warehouse", new Warehouse());
        model.addAttribute("isEdit", false);
        return "warehouses/form";
    }

    @PostMapping
    public String createWarehouse(@ModelAttribute Warehouse warehouse,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (warehouse.getLocation() == null || warehouse.getLocation().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Местоположение обязательно");
                return "redirect:/warehouses/new";
            }

            warehouseService.createWarehouse(warehouse);
            redirectAttributes.addFlashAttribute("success", "Склад создан");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/warehouses";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            Warehouse warehouse = warehouseService.getWarehouseById(id);
            model.addAttribute("warehouse", warehouse);
            model.addAttribute("isEdit", true);
            return "warehouses/form";
        } catch (RuntimeException e) {
            return "redirect:/warehouses";
        }
    }

    @PostMapping("/update/{id}")
    public String updateWarehouse(@PathVariable String id,
                                  @ModelAttribute Warehouse warehouse,
                                  RedirectAttributes redirectAttributes) {
        try {
            warehouseService.updateWarehouse(id, warehouse);
            redirectAttributes.addFlashAttribute("success", "Склад обновлён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/warehouses";
    }

    @GetMapping("/delete/{id}")
    public String deleteWarehouse(@PathVariable String id,
                                  RedirectAttributes redirectAttributes) {
        try {
            warehouseService.deleteWarehouse(id);
            redirectAttributes.addFlashAttribute("success", "Склад удалён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/warehouses";
    }

    @GetMapping("/search")
    public String searchWarehouses(@RequestParam(required = false) String location,
                                   Model model) {
        if (location != null && !location.trim().isEmpty()) {
            List<Warehouse> warehouses = warehouseService.searchByLocation(location);
            List<Warehouse> allWarehouses = warehouseService.getAllWarehouses();
            model.addAttribute("warehouses", warehouses);
            model.addAttribute("warehouseAnalytics", warehouseForecastService.buildOverallSummary(allWarehouses));
            model.addAttribute("avgShortageByWarehouse", analyticsService.getAverageShortageByWarehouse());
            model.addAttribute("usedCapacityByWarehouse", analyticsService.getUsedCapacityByWarehouse());
            model.addAttribute("searchTerm", location);
            return "warehouses/list";
        } else {
            return "redirect:/warehouses";
        }
    }

    @GetMapping("/{id}/inventory")
    public String viewWarehouseInventory(@PathVariable String id, Model model) {
        try {
            Warehouse warehouse = warehouseService.getWarehouseById(id);
            model.addAttribute("warehouse", warehouse);
            Map<String, Double> avgShortageByWarehouse = analyticsService.getAverageShortageByWarehouse();
            model.addAttribute("averageShortage", avgShortageByWarehouse.getOrDefault(id, 0.0));
            Map<String, Integer> usedCapacityByWarehouse = analyticsService.getUsedCapacityByWarehouse();
            model.addAttribute("usedCapacity", usedCapacityByWarehouse.getOrDefault(id, 0));
            return "warehouses/inventory";
        } catch (RuntimeException e) {
            return "redirect:/warehouses";
        }
    }
}
