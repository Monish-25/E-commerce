package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.model.Product;
import com.srisaravana.marketing.service.CatalogService;
import com.srisaravana.marketing.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductController {

    private final ProductService productService;
    private final CatalogService catalogService;

    public ProductController(ProductService productService, CatalogService catalogService) {
        this.productService = productService;
        this.catalogService = catalogService;
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) String search,
                           @RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) Long brandId,
                           Model model) {
        model.addAttribute("products", productService.findFiltered(search, categoryId, brandId));
        model.addAttribute("categories", catalogService.findAllCategories());
        model.addAttribute("brands", catalogService.findAllBrands());
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedBrandId", brandId);
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("product", product);
        return "product-detail";
    }
}
