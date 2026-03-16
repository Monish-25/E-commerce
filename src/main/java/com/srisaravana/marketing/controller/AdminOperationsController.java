package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.model.CustomerOrder;
import com.srisaravana.marketing.model.OrderStatus;
import com.srisaravana.marketing.service.OrderService;
import com.srisaravana.marketing.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminOperationsController {

    private final UserService userService;
    private final OrderService orderService;

    public AdminOperationsController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping("/dealers")
    public String dealerApprovals(Model model) {
        model.addAttribute("dealers", userService.findShopOwners());
        return "admin/dealers";
    }

    @PostMapping("/dealers/{id}/approve")
    public String approveDealer(@PathVariable Long id) {
        userService.approveDealer(id);
        return "redirect:/admin/dealers";
    }

    @GetMapping("/orders")
    public String adminOrders(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return "redirect:/admin/orders";
    }

    @GetMapping("/orders/{id}/invoice")
    public String adminInvoice(@PathVariable Long id, Model model) {
        CustomerOrder order = orderService.findById(id);
        model.addAttribute("order", order);
        return "invoice";
    }
}
