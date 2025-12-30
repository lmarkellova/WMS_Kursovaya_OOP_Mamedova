package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Inventory;
import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.ProductStatus;
import com.example.warehouse.service.InventoryService;
import com.example.warehouse.service.ProductService;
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
@RequestMapping({"/products", "/catalog"})
public class WebProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    public String listProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("statuses", ProductStatus.values());
        model.addAttribute("isEdit", false);
        return "products/form";
    }

    @PostMapping
    public String createProduct(@ModelAttribute Product product,
                                RedirectAttributes redirectAttributes) {
        try {
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название товара обязательно");
                return "redirect:/catalog/new";
            }
            if (product.getStatus() == null) {
                product.setStatus(ProductStatus.AVAILABLE);
            }
            productService.createProduct(product);
            redirectAttributes.addFlashAttribute("success", "Товар создан");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/catalog";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            Product product = productService.getProductById(id);
            model.addAttribute("product", product);
            model.addAttribute("statuses", ProductStatus.values());
            model.addAttribute("isEdit", true);
            return "products/form";
        } catch (RuntimeException e) {
            return "redirect:/catalog";
        }
    }

    @GetMapping("/{id:[a-fA-F0-9\\-]+}")
    public String viewProduct(@PathVariable String id, Model model) {
        try {
            Product product = productService.getProductById(id);
            List<Inventory> inventoryList = inventoryService.getInventoryByProductId(id);
            model.addAttribute("product", product);
            model.addAttribute("inventoryList", inventoryList);
            return "products/detail";
        } catch (RuntimeException e) {
            return "redirect:/catalog";
        }
    }

    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable String id,
                                @ModelAttribute Product product,
                                RedirectAttributes redirectAttributes) {
        try {
            productService.updateProduct(id, product);
            redirectAttributes.addFlashAttribute("success", "Товар обновлён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/catalog";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable String id,
                                RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Товар удалён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }

        return "redirect:/catalog";
    }

    @GetMapping("/search")
    public String searchProducts(@RequestParam(required = false) String name,
                                 Model model) {
        if (name != null && !name.trim().isEmpty()) {
            List<Product> products = productService.searchByName(name);
            model.addAttribute("products", products);
            model.addAttribute("searchTerm", name);
            return "products/list";
        } else {
            return "redirect:/catalog";
        }
    }
}
