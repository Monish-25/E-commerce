package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.dto.CheckoutForm;
import com.srisaravana.marketing.model.CustomerOrder;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.service.CartService;
import com.srisaravana.marketing.service.OrderService;
import com.srisaravana.marketing.service.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {

    private final UserService userService;
    private final CartService cartService;
    private final OrderService orderService;

    public OrderController(UserService userService, CartService cartService, OrderService orderService) {
        this.userService = userService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/checkout")
    public String checkout(Principal principal, Model model) {
        User user = userService.getRequiredUser(principal);
        boolean dealerAccess = userService.hasDealerAccess(user);
        model.addAttribute("checkoutForm", new CheckoutForm());
        model.addAttribute("cartItems", cartService.getCartItems(user));
        model.addAttribute("cartTotal", cartService.getCartTotal(user, dealerAccess));
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(Principal principal,
                             @Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User user = userService.getRequiredUser(principal);
        boolean dealerAccess = userService.hasDealerAccess(user);

        if (bindingResult.hasErrors()) {
            model.addAttribute("cartItems", cartService.getCartItems(user));
            model.addAttribute("cartTotal", cartService.getCartTotal(user, dealerAccess));
            return "checkout";
        }

        CustomerOrder order = orderService.placeOrder(user, form, dealerAccess);
        redirectAttributes.addFlashAttribute("message", "Order placed successfully");
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/orders")
    public String orders(Principal principal, Model model) {
        User user = userService.getRequiredUser(principal);
        model.addAttribute("orders", orderService.findOrdersForUser(user));
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(Principal principal, @PathVariable Long id, Model model) {
        User user = userService.getRequiredUser(principal);
        CustomerOrder order = orderService.findOrdersForUser(user).stream()
                .filter(current -> current.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        model.addAttribute("order", order);
        return "order-detail";
    }

    @GetMapping("/orders/{id}/invoice")
    public String invoice(Principal principal, @PathVariable Long id, Model model) {
        User user = userService.getRequiredUser(principal);
        CustomerOrder order = orderService.findOrdersForUser(user).stream()
                .filter(current -> current.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        model.addAttribute("order", order);
        return "invoice";
    }
}
