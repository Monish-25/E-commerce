package com.srisaravana.marketing.service;

import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.repository.ProductRepository;
import com.srisaravana.marketing.repository.UserRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final CartService cartService;

    public DashboardService(ProductRepository productRepository,
                            UserRepository userRepository,
                            OrderService orderService,
                            CartService cartService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.cartService = cartService;
    }

    public Map<String, Object> adminSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("products", productRepository.count());
        summary.put("users", userRepository.count());
        summary.put("orders", orderService.findAllOrders().size());
        summary.put("pendingDealers", userRepository.findAll().stream().filter(User::isShopOwner).filter(user -> !user.isDealerApproved()).count());
        return summary;
    }

    public Map<String, Object> userSummary(User user, boolean dealerAccess) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("orders", orderService.findOrdersForUser(user).size());
        summary.put("cartItems", cartService.getCartCount(user));
        summary.put("cartTotal", cartService.getCartTotal(user, dealerAccess));
        summary.put("dealerAccess", dealerAccess);
        summary.put("buyerType", dealerAccess ? "Approved Dealer" : user.isShopOwner() ? "Pending Dealer" : "Retail Customer");
        return summary;
    }
}
