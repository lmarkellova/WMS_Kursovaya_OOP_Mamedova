package com.example.warehouse.controller.web;

import com.example.warehouse.service.InventoryService;
import com.example.warehouse.service.ProductService;
import com.example.warehouse.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String home(Model model) {
        long warehouseCount = warehouseService.getAllWarehouses().size();
        long inventoryCount = inventoryService.getAllInventory().size();
        long productCount = productService.getAllProducts().size();

        model.addAttribute("warehouseCount", warehouseCount);
        model.addAttribute("inventoryCount", inventoryCount);
        model.addAttribute("productCount", productCount);
        return "home";  // ← Возвращаем home.html
    }
}
