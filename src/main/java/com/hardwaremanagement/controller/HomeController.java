package com.hardwaremanagement.controller;

import com.hardwaremanagement.service.ProductService;
import com.hardwaremanagement.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.PageRequest;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public HomeController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredProducts", productService.findAll(PageRequest.of(0, 4)).getContent());
        model.addAttribute("categories", categoryService.findAll());
        return "home";
    }
}
