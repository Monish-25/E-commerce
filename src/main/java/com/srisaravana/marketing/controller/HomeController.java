package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.service.CatalogService;
import com.srisaravana.marketing.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CatalogService catalogService;

    public HomeController(ProductService productService, CatalogService catalogService) {
        this.productService = productService;
        this.catalogService = catalogService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", catalogService.findAllCategories());
        model.addAttribute("brands", catalogService.findAllBrands());
        return "index";
    }
}
