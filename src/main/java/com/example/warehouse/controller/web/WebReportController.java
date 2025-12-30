package com.example.warehouse.controller.web;

import com.example.warehouse.entity.Product;
import com.example.warehouse.entity.Order;
import com.example.warehouse.entity.Warehouse;
import com.example.warehouse.service.AnalyticsService;
import com.example.warehouse.service.ProductStockAverage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/reports")
public class WebReportController {

    @Autowired
    private AnalyticsService analyticsService;

    private static final int REPORT_LIMIT = 3;

    @GetMapping
    public String showReports(Model model) {
        List<Warehouse> topWarehouses = analyticsService.getTopWarehousesByStock(REPORT_LIMIT);
        List<Product> lowStockProducts = analyticsService.getLowStockProducts(REPORT_LIMIT);
        List<Order> topOrders = analyticsService.getTopOrdersByTotal(REPORT_LIMIT);
        List<ProductStockAverage> averageStockByProduct = analyticsService
                .getAverageStockByProductLastQuarter(REPORT_LIMIT);
        model.addAttribute("topWarehouses", topWarehouses);
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("topOrders", topOrders);
        model.addAttribute("averageStockByProduct", averageStockByProduct);
        model.addAttribute("reportLimit", REPORT_LIMIT);
        return "reports/list";
    }
}
