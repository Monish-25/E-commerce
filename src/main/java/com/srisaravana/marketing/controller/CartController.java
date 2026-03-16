package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.service.CartService;
import com.srisaravana.marketing.service.ProductService;
import com.srisaravana.marketing.service.UserService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CartController {

    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;

    public CartController(CartService cartService, ProductService productService, UserService userService) {
        this.cartService = cartService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping("/cart")
    public String cart(Principal principal, Model model) {
        User user = userService.getRequiredUser(principal);
        boolean dealerAccess = userService.hasDealerAccess(user);
        model.addAttribute("cartItems", cartService.getCartItems(user));
        model.addAttribute("cartTotal", cartService.getCartTotal(user, dealerAccess));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(Principal principal,
                            @RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getRequiredUser(principal);
        cartService.addToCart(user, productService.findById(productId), quantity);
        redirectAttributes.addFlashAttribute("message", "Product added to cart");
        return "redirect:/cart";
    }

    @PostMapping("/cart/{id}/update")
    public String updateCartItem(Principal principal,
                                 @PathVariable Long id,
                                 @RequestParam int quantity) {
        User user = userService.getRequiredUser(principal);
        cartService.updateQuantity(user, id, quantity);
        return "redirect:/cart";
    }
}
