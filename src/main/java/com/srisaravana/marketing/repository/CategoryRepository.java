package com.srisaravana.marketing.repository;

import com.srisaravana.marketing.model.Category;
import com.srisaravana.marketing.model.CategoryType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNameIgnoreCase(String name);

    List<Category> findByType(CategoryType type);
}
