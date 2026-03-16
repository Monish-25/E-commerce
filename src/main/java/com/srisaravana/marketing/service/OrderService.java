package com.srisaravana.marketing.service;

import com.srisaravana.marketing.dto.CheckoutForm;
import com.srisaravana.marketing.model.CartItem;
import com.srisaravana.marketing.model.CustomerOrder;
import com.srisaravana.marketing.model.OrderItem;
import com.srisaravana.marketing.model.OrderStatus;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.repository.CustomerOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final CartService cartService;

    public OrderService(CustomerOrderRepository customerOrderRepository, CartService cartService) {
        this.customerOrderRepository = customerOrderRepository;
        this.cartService = cartService;
    }

    public List<CustomerOrder> findOrdersForUser(User user) {
        return customerOrderRepository.findByUser_IdOrderByCreatedAtDesc(user.getId());
    }

    public List<CustomerOrder> findAllOrders() {
        return customerOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    public CustomerOrder findById(Long id) {
        return customerOrderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    @Transactional
    public CustomerOrder placeOrder(User user, CheckoutForm form, boolean dealerAccess) {
        List<CartItem> cartItems = cartService.getCartItems(user);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingName(form.getShippingName().trim());
        order.setShippingPhone(form.getShippingPhone().trim());
        order.setShippingAddress(form.getShippingAddress().trim());
        order.setGstNumber(dealerAccess ? user.getGstNumber() : null);
        order.setBuyerType(dealerAccess ? "DEALER" : "CUSTOMER");

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartService.resolvePrice(cartItem.getProduct(), dealerAccess));
            orderItem.setLineTotal(orderItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            total = total.add(orderItem.getLineTotal());
            order.getItems().add(orderItem);
        }
        order.setTotalAmount(total);

        CustomerOrder savedOrder = customerOrderRepository.save(order);
        cartService.clearCart(user);
        return savedOrder;
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {
        CustomerOrder order = findById(orderId);
        order.setStatus(status);
        customerOrderRepository.save(order);
    }
}
