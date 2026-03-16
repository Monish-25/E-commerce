package com.srisaravana.marketing.service;

import com.srisaravana.marketing.dto.ProductForm;
import com.srisaravana.marketing.model.Brand;
import com.srisaravana.marketing.model.Category;
import com.srisaravana.marketing.model.Product;
import com.srisaravana.marketing.repository.BrandRepository;
import com.srisaravana.marketing.repository.CategoryRepository;
import com.srisaravana.marketing.repository.ProductRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    public ProductService(ProductRepository productRepository,
                          BrandRepository brandRepository,
                          CategoryRepository categoryRepository,
                          FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.fileStorageService = fileStorageService;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public List<Product> findFiltered(String search, Long categoryId, Long brandId) {
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return productRepository.findAll().stream()
                .filter(product -> normalizedSearch.isBlank()
                        || product.getName().toLowerCase(Locale.ROOT).contains(normalizedSearch)
                        || (product.getDescription() != null && product.getDescription().toLowerCase(Locale.ROOT).contains(normalizedSearch)))
                .filter(product -> categoryId == null || product.getCategory().getId().equals(categoryId))
                .filter(product -> brandId == null || product.getBrand().getId().equals(brandId))
                .toList();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    public ProductForm toForm(Product product) {
        ProductForm form = new ProductForm();
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setDealerPrice(product.getDealerPrice());
        form.setRetailPrice(product.getRetailPrice());
        form.setStockQuantity(product.getStockQuantity());
        form.setImageUrl(product.getImageUrl());
        form.setBrandId(product.getBrand().getId());
        form.setCategoryId(product.getCategory().getId());
        return form;
    }

    @Transactional
    public Product create(ProductForm form) {
        Product product = new Product();
        applyForm(product, form);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductForm form) {
        Product product = findById(id);
        applyForm(product, form);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    private void applyForm(Product product, ProductForm form) {
        Brand brand = brandRepository.findById(form.getBrandId())
                .orElseThrow(() -> new IllegalArgumentException("Brand not found"));
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        String storedImage = fileStorageService.storeProductImage(form.getImageFile());
        String imageUrl = StringUtils.hasText(storedImage) ? storedImage : form.getImageUrl();

        product.setName(form.getName().trim());
        product.setDescription(form.getDescription().trim());
        product.setDealerPrice(form.getDealerPrice());
        product.setRetailPrice(form.getRetailPrice());
        product.setStockQuantity(form.getStockQuantity());
        product.setImageUrl(imageUrl);
        product.setBrand(brand);
        product.setCategory(category);
    }
}
