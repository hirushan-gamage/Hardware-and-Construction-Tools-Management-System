package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.CatalogProductDTO;
import com.hardwaremanagement.service.CategoryService;
import com.hardwaremanagement.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private static final int CATALOG_PAGE_SIZE = 12;

    private final ProductService productService;
    private final CategoryService categoryService;

    public CatalogController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String catalog(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String brand,
                          @RequestParam(required = false, defaultValue = "default") String sort,
                          @RequestParam(defaultValue = "0") int page,
                          Model model) {
        int safePage = Math.max(0, page);
        Sort sortSpec = resolveSort(sort);

        Page<CatalogProductDTO> products = productService.searchPublicCatalog(
                keyword,
                categoryId,
                brand,
                PageRequest.of(safePage, CATALOG_PAGE_SIZE, sortSpec)
        );

        List<String> brands = productService.findDistinctPublicBrands();

        model.addAttribute("products", products.getContent());
        model.addAttribute("page", products);
        model.addAttribute("totalProducts", products.getTotalElements());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brands);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("selectedSort", sort);
        return "catalog/list";
    }

    @GetMapping("/{productId}")
    public String productDetail(@PathVariable String productId, Model model) {
        Optional<CatalogProductDTO> productOpt = productService.findPublicProduct(productId);
        if (productOpt.isEmpty()) {
            model.addAttribute("notFound", true);
            model.addAttribute("requestedProductId", productId);
            return "catalog/detail";
        }

        CatalogProductDTO product = productOpt.get();
        List<CatalogProductDTO> relatedProducts = productService.findRelatedPublicProducts(
                product.getCategoryId(),
                product.getId(),
                4
        );

        model.addAttribute("notFound", false);
        model.addAttribute("product", product);
        model.addAttribute("stockStatus", product.getStockStatus());
        model.addAttribute("relatedProducts", relatedProducts);
        return "catalog/detail";
    }

    private Sort resolveSort(String sort) {
        if ("price_asc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Order.asc("sellingPrice"), Sort.Order.asc("name"));
        }
        if ("price_desc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Order.desc("sellingPrice"), Sort.Order.asc("name"));
        }
        if ("name_asc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Order.asc("name"));
        }
        return Sort.by(Sort.Order.asc("id"));
    }
}
