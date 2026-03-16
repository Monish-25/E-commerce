package com.srisaravana.marketing.service;

import com.srisaravana.marketing.model.CartItem;
import com.srisaravana.marketing.model.Product;
import com.srisaravana.marketing.model.User;
import com.srisaravana.marketing.repository.CartItemRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;

    public CartService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    public List<CartItem> getCartItems(User user) {
        return cartItemRepository.findByUser_IdOrderByIdAsc(user.getId());
    }

    public long getCartCount(User user) {
        return cartItemRepository.countByUser_Id(user.getId());
    }

    public BigDecimal getCartTotal(User user, boolean dealerAccess) {
        return getCartItems(user).stream()
                .map(item -> resolvePrice(item.getProduct(), dealerAccess)
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public void addToCart(User user, Product product, int quantity) {
        CartItem item = cartItemRepository.findByUser_IdAndProduct_Id(user.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });
        item.setQuantity(item.getQuantity() + Math.max(quantity, 1));
        cartItemRepository.save(item);
    }

    @Transactional
    public void updateQuantity(User user, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to the current user");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUser_Id(user.getId());
    }

    public BigDecimal resolvePrice(Product product, boolean dealerAccess) {
        return dealerAccess ? product.getDealerPrice() : product.getRetailPrice();
    }
}
