package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.service.CartService;
import com.srisaravana.marketing.service.UserService;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;
    private final CartService cartService;

    public GlobalModelAttributes(UserService userService, CartService cartService) {
        this.userService = userService;
        this.cartService = cartService;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userService.findByEmail(principal.getName()).orElse(null);
    }

    @ModelAttribute("dealerAccess")
    public boolean dealerAccess(Principal principal) {
        User user = currentUser(principal);
        return user != null && userService.hasDealerAccess(user);
    }

    @ModelAttribute("cartCount")
    public long cartCount(Principal principal) {
        User user = currentUser(principal);
        return user == null ? 0 : cartService.getCartCount(user);
    }
}
