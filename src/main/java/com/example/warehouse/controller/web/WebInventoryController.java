package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.service.InventoryService;
import com.example.warehouse.service.ProductService;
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

@Controller
@RequestMapping("/inventory")
public class WebInventoryController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String listInventory(Model model) {
        List<Inventory> inventoryList = inventoryService.getAllInventory();
        model.addAttribute("inventoryList", inventoryList);
        return "inventory/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Warehouse> warehouses = warehouseService.getAllWarehouses();
        List<Product> products = productService.getAllProducts();
        model.addAttribute("inventory", new Inventory());
        model.addAttribute("warehouses", warehouses);
        model.addAttribute("products", products);
        model.addAttribute("isEdit", false);
        return "inventory/form";
    }

    @PostMapping
    public String createInventory(@ModelAttribute Inventory inventory,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (inventory.getProduct() == null || inventory.getProduct().getProductId() == null) {
                redirectAttributes.addFlashAttribute("error", "Выберите товар");
                return "redirect:/inventory/new";
            }
            if (inventory.getWarehouse() == null || inventory.getWarehouse().getId() == null) {
                redirectAttributes.addFlashAttribute("error", "Выберите склад");
                return "redirect:/inventory/new";
            }

            Product product = productService.getProductById(inventory.getProduct().getProductId());
            Warehouse warehouse = warehouseService.getWarehouseById(inventory.getWarehouse().getId());
            inventory.setProduct(product);
            inventory.setWarehouse(warehouse);

            inventoryService.createInventory(inventory);
            redirectAttributes.addFlashAttribute("success", "Товар добавлен на склад");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/inventory";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            Inventory inventory = inventoryService.getInventoryById(id);
            List<Warehouse> warehouses = warehouseService.getAllWarehouses();
            List<Product> products = productService.getAllProducts();

            model.addAttribute("inventory", inventory);
            model.addAttribute("warehouses", warehouses);
            model.addAttribute("products", products);
            model.addAttribute("isEdit", true);
            return "inventory/form";
        } catch (RuntimeException e) {
            return "redirect:/inventory";
        }
    }

    @PostMapping("/update/{id}")
    public String updateInventory(@PathVariable String id,
                                  @ModelAttribute Inventory inventory,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (inventory.getProduct() == null || inventory.getProduct().getProductId() == null) {
                redirectAttributes.addFlashAttribute("error", "Выберите товар");
                return "redirect:/inventory/edit/" + id;
            }
            if (inventory.getWarehouse() == null || inventory.getWarehouse().getId() == null) {
                redirectAttributes.addFlashAttribute("error", "Выберите склад");
                return "redirect:/inventory/edit/" + id;
            }

            Product product = productService.getProductById(inventory.getProduct().getProductId());
            Warehouse warehouse = warehouseService.getWarehouseById(inventory.getWarehouse().getId());
            inventory.setProduct(product);
            inventory.setWarehouse(warehouse);

            inventoryService.updateInventory(id, inventory);
            redirectAttributes.addFlashAttribute("success", "Товар обновлён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/inventory";
    }

    @GetMapping("/delete/{id}")
    public String deleteInventory(@PathVariable String id,
                                  RedirectAttributes redirectAttributes) {
        try {
            inventoryService.deleteInventory(id);
            redirectAttributes.addFlashAttribute("success", "Товар удалён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/inventory";
    }

    @GetMapping("/search")
    public String searchInventory(@RequestParam(required = false) String name,
                                  Model model) {
        if (name != null && !name.trim().isEmpty()) {
            List<Inventory> inventoryList = inventoryService.searchByName(name);
            model.addAttribute("inventoryList", inventoryList);
            model.addAttribute("searchTerm", name);
            return "inventory/list";
        } else {
            return "redirect:/inventory";
        }
    }

    @GetMapping("/{id}/remove-warehouse")
    public String removeFromWarehouse(@PathVariable String id,
                                      RedirectAttributes redirectAttributes) {
        try {
            Inventory inventory = inventoryService.getInventoryById(id);
            inventory.setWarehouse(null);
            inventoryService.updateInventory(id, inventory);
            redirectAttributes.addFlashAttribute("success", "Товар убран со склада");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/inventory";
    }
}
