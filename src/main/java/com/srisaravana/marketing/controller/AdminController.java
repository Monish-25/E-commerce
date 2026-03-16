package com.srisaravana.marketing.controller;

import com.srisaravana.marketing.dto.ProductForm;
import com.srisaravana.marketing.service.CatalogService;
import com.srisaravana.marketing.service.DashboardService;
import com.srisaravana.marketing.service.OrderService;
import com.srisaravana.marketing.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final CatalogService catalogService;
    private final DashboardService dashboardService;
    private final OrderService orderService;

    public AdminController(ProductService productService,
                           CatalogService catalogService,
                           DashboardService dashboardService,
                           OrderService orderService) {
        this.productService = productService;
        this.catalogService = catalogService;
        this.dashboardService = dashboardService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("summary", dashboardService.adminSummary());
        model.addAttribute("recentOrders", orderService.findAllOrders().stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String adminProducts(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("pageTitle", "Add product");
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("brands", catalogService.findAllBrands());
        model.addAttribute("categories", catalogService.findAllCategories());
        model.addAttribute("formAction", "/admin/products");
        return "admin/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Edit product");
        model.addAttribute("productForm", productService.toForm(productService.findById(id)));
        model.addAttribute("brands", catalogService.findAllBrands());
        model.addAttribute("categories", catalogService.findAllCategories());
        model.addAttribute("formAction", "/admin/products/" + id);
        model.addAttribute("editing", true);
        return "admin/product-form";
    }

    @PostMapping("/products")
    public String createProduct(@Valid @ModelAttribute("productForm") ProductForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add product");
            model.addAttribute("brands", catalogService.findAllBrands());
            model.addAttribute("categories", catalogService.findAllCategories());
            model.addAttribute("formAction", "/admin/products");
            return "admin/product-form";
        }

        productService.create(form);
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("productForm") ProductForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit product");
            model.addAttribute("brands", catalogService.findAllBrands());
            model.addAttribute("categories", catalogService.findAllCategories());
            model.addAttribute("formAction", "/admin/products/" + id);
            model.addAttribute("editing", true);
            return "admin/product-form";
        }

        productService.update(id, form);
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }
}
