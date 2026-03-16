package com.srisaravana.marketing.service;

import com.srisaravana.marketing.model.Brand;
import com.srisaravana.marketing.model.Category;
import com.srisaravana.marketing.repository.BrandRepository;
import com.srisaravana.marketing.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(BrandRepository brandRepository, CategoryRepository categoryRepository) {
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Brand> findAllBrands() {
        return brandRepository.findAll();
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAll();
    }
}
