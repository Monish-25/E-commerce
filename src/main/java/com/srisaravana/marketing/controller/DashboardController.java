package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.model.CustomerOrder;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.service.DashboardService;
import com.srisaravana.marketing.service.OrderService;
import com.srisaravana.marketing.service.UserService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserService userService;
    private final DashboardService dashboardService;
    private final OrderService orderService;

    public DashboardController(UserService userService,
                               DashboardService dashboardService,
                               OrderService orderService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.getRequiredUser(principal);
        boolean dealerAccess = userService.hasDealerAccess(user);
        model.addAttribute("summary", dashboardService.userSummary(user, dealerAccess));
        model.addAttribute("recentOrders", orderService.findOrdersForUser(user).stream().limit(5).toList());
        return "dashboard";
    }
}
