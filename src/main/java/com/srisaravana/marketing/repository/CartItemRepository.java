package com.srisaravana.marketing.repository;

import com.srisaravana.marketing.model.CartItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser_IdOrderByIdAsc(Long userId);

    Optional<CartItem> findByUser_IdAndProduct_Id(Long userId, Long productId);

    long countByUser_Id(Long userId);

    void deleteByUser_Id(Long userId);
}
