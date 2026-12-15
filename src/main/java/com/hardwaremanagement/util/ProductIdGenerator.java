package com.hardwaremanagement.util;

import com.hardwaremanagement.model.Category;
import com.hardwaremanagement.repository.ProductRepository;
import org.springframework.stereotype.Component;

@Component
public class ProductIdGenerator {

    private final ProductRepository productRepository;

    public ProductIdGenerator(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Next SKU for a category: {@code {prefix}-{4-digit-seq}} using category {@code skuPrefix} when set.
     */
    public String generateForCategory(Category category) {
        String prefix = resolvePrefix(category);
        long seq = productRepository.countByCategoryId(category.getId()) + 1;
        String candidate;
        do {
            candidate = prefix + "-" + String.format("%04d", seq);
            seq++;
        } while (productRepository.existsByProductId(candidate));

        return candidate;
    }

    private String resolvePrefix(Category category) {
        if (category.getSkuPrefix() != null && !category.getSkuPrefix().isBlank()) {
            String p = category.getSkuPrefix().trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
            if (!p.isEmpty()) {
                return p.length() > 10 ? p.substring(0, 10) : p;
            }
        }
        return fallbackFromCategoryName(category.getName());
    }

    private String fallbackFromCategoryName(String name) {
        if (name == null || name.isBlank()) {
            return "SKU";
        }
        String[] words = name.trim().split("\\s+");
        StringBuilder prefix = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                prefix.append(Character.toUpperCase(word.charAt(0)));
            }
        }
        String p = prefix.toString().replaceAll("[^A-Z0-9]", "");
        if (p.isEmpty()) {
            return "SKU";
        }
        return p.length() > 6 ? p.substring(0, 6) : p;
    }
}
