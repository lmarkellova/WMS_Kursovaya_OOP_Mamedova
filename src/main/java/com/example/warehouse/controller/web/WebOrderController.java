package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Product;
import com.example.warehouse.service.OrderService;
import com.example.warehouse.service.OrderSummary;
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
@RequestMapping("/orders")
public class WebOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String listOrders(Model model) {
        List<OrderSummary> orders = orderService.getOrdersWithTotals();
        model.addAttribute("orders", orders);
        return "orders/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("order", new Order());
        model.addAttribute("isEdit", false);
        return "orders/form";
    }

    @PostMapping
    public String createOrder(@ModelAttribute Order order,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.createOrder(order);
            redirectAttributes.addFlashAttribute("success", "Заказ создан");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        try {
            Order order = orderService.getOrderById(id);
            model.addAttribute("order", order);
            model.addAttribute("isEdit", true);
            return "orders/form";
        } catch (RuntimeException e) {
            return "redirect:/orders";
        }
    }

    @PostMapping("/update/{id}")
    public String updateOrder(@PathVariable String id,
                              @ModelAttribute Order order,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrder(id, order);
            redirectAttributes.addFlashAttribute("success", "Заказ обновлён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable String id, Model model) {
        try {
            Order order = orderService.getOrderById(id);
            OrderSummary summary = orderService.getOrderSummary(id);
            List<Product> products = productService.getAllProducts();
            model.addAttribute("order", order);
            model.addAttribute("summary", summary);
            model.addAttribute("products", products);
            return "orders/detail";
        } catch (RuntimeException e) {
            return "redirect:/orders";
        }
    }

    @PostMapping("/{id}/items")
    public String addItem(@PathVariable String id,
                          @RequestParam String productId,
                          @RequestParam Integer quantity,
                          RedirectAttributes redirectAttributes) {
        try {
            if (quantity == null || quantity < 0) {
                redirectAttributes.addFlashAttribute("error", "Количество должно быть >= 0");
                return "redirect:/orders/" + id;
            }
            orderService.addItem(id, productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Позиция добавлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @GetMapping("/{orderId}/items/{itemId}/delete")
    public String deleteItem(@PathVariable String orderId,
                             @PathVariable String itemId,
                             RedirectAttributes redirectAttributes) {
        try {
            orderService.removeItem(orderId, itemId);
            redirectAttributes.addFlashAttribute("success", "Позиция удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/orders/" + orderId;
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable String id,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("success", "Заказ удалён");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/orders";
    }
}
