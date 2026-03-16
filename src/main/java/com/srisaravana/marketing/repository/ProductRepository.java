package com.srisaravana.marketing.repository;

import com.srisaravana.marketing.model.CategoryType;
import com.srisaravana.marketing.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory_Type(CategoryType type);

    List<Product> findByBrand_NameIgnoreCase(String brandName);

    List<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
}
