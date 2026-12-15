package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.ProductDTO;
import com.hardwaremanagement.dto.StockAdjustmentDTO;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.enums.InventoryItemType;
import com.hardwaremanagement.service.CategoryService;
import com.hardwaremanagement.service.ProductService;
import com.hardwaremanagement.service.StockAdjustmentService;
import com.hardwaremanagement.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final StockAdjustmentService stockAdjustmentService;
    private final com.hardwaremanagement.service.FileStorageService fileStorageService;

    public ProductController(ProductService productService, CategoryService categoryService,
            SupplierService supplierService, StockAdjustmentService stockAdjustmentService,
            com.hardwaremanagement.service.FileStorageService fileStorageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.stockAdjustmentService = stockAdjustmentService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String listProducts(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) InventoryItemType inventoryType,
            Model model) {
        Page<Product> products;

        if ("low".equalsIgnoreCase(status)) {
            model.addAttribute("products", productService.findLowStock());
            model.addAttribute("statusFilter", "low");
        } else if ("out".equalsIgnoreCase(status)) {
            model.addAttribute("products", productService.findOutOfStock());
            model.addAttribute("statusFilter", "out");
        } else if (keyword != null && !keyword.isBlank()) {
            products = productService.search(keyword, categoryId, PageRequest.of(page, 10));
            model.addAttribute("products", products.getContent());
            model.addAttribute("page", products);
            model.addAttribute("keyword", keyword);
        } else if (categoryId != null) {
            products = productService.findByCategory(categoryId, PageRequest.of(page, 10));
            model.addAttribute("products", products.getContent());
            model.addAttribute("page", products);
        } else if (inventoryType != null) {
            products = productService.findByInventoryType(inventoryType, PageRequest.of(page, 10));
            model.addAttribute("products", products.getContent());
            model.addAttribute("page", products);
            model.addAttribute("inventoryTypeFilter", inventoryType);
        } else {
            products = productService.findAll(PageRequest.of(page, 10));
            model.addAttribute("products", products.getContent());
            model.addAttribute("page", products);
        }

        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("inventoryItemTypes", InventoryItemType.values());
        model.addAttribute("productService", productService);
        return "products/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("inventoryItemTypes", InventoryItemType.values());
        return "products/form";
    }

    @PostMapping("/add")
    public String addProduct(@Valid @ModelAttribute ProductDTO productDTO, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("inventoryItemTypes", InventoryItemType.values());
            return "products/form";
        }

        if (productDTO.getImageFile() != null && !productDTO.getImageFile().isEmpty()) {
            String imageUrl = fileStorageService.storeFile(productDTO.getImageFile());
            productDTO.setImageUrl(imageUrl);
        }

        try {
            productService.save(productDTO);
        } catch (IllegalArgumentException ex) {
            result.reject("error.save", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("inventoryItemTypes", InventoryItemType.values());
            return "products/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Product added successfully");
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        ProductDTO dto = ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .categoryId(product.getCategory().getId())
                .description(product.getDescription())
                .location(product.getLocation())
                .costPrice(product.getCostPrice())
                .profitPercent(product.getProfitPercent())
                .quantity(product.getQuantity())
                .reorderLimit(product.getReorderLimit())
                .imageUrl(product.getImageUrl())
                .supplierId(product.getSupplier() != null ? product.getSupplier().getId() : null)
                .inventoryItemType(product.getInventoryItemType())
                .productId(product.getProductId())
                .sellingPrice(product.getSellingPrice())
                .build();

        model.addAttribute("productDTO", dto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("inventoryItemTypes", InventoryItemType.values());
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, @Valid @ModelAttribute ProductDTO productDTO,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("inventoryItemTypes", InventoryItemType.values());
            return "products/form";
        }

        if (productDTO.getImageFile() != null && !productDTO.getImageFile().isEmpty()) {
            String imageUrl = fileStorageService.storeFile(productDTO.getImageFile());
            productDTO.setImageUrl(imageUrl);
        } else {
            Product existingProduct = productService.findById(id);
            productDTO.setImageUrl(existingProduct.getImageUrl());
        }

        productDTO.setId(id);
        try {
            productService.save(productDTO);
        } catch (IllegalArgumentException ex) {
            result.reject("error.save", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("inventoryItemTypes", InventoryItemType.values());
            return "products/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully");
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully");
        return "redirect:/products";
    }

    @GetMapping("/low-stock")
    public String lowStock(Model model) {
        model.addAttribute("products", productService.findLowStock());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statusFilter", "low");
        model.addAttribute("productService", productService);
        return "products/list";
    }

    @GetMapping("/out-of-stock")
    public String outOfStock(Model model) {
        model.addAttribute("products", productService.findOutOfStock());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statusFilter", "out");
        model.addAttribute("productService", productService);
        return "products/list";
    }

    @GetMapping("/adjust/{id}")
    public String adjustForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("stockAdjustmentDTO", new StockAdjustmentDTO());
        model.addAttribute("adjustments", stockAdjustmentService.findByProduct(id));
        return "products/adjust";
    }

    @PostMapping("/adjust/{id}")
    public String adjustStock(@PathVariable Long id, @Valid @ModelAttribute StockAdjustmentDTO dto,
            BindingResult result, Authentication auth, Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("product", productService.findById(id));
            model.addAttribute("adjustments", stockAdjustmentService.findByProduct(id));
            return "products/adjust";
        }

        stockAdjustmentService.applyAdjustment(id, dto, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Stock adjusted successfully");
        return "redirect:/products";
    }
}
