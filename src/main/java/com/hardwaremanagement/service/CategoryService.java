package com.hardwaremanagement.service;

import com.hardwaremanagement.model.Category;
import com.hardwaremanagement.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category save(String name) {
        log.info("Saving category by name: {}", name);
        Category category = Category.builder().name(name).build();
        return categoryRepository.save(category);
    }

    @Transactional
    public Category save(Category category) {
        log.info("Saving category: {}", category.getName());
        if (category.getSkuPrefix() != null && !category.getSkuPrefix().isBlank()) {
            category.setSkuPrefix(category.getSkuPrefix().trim().toUpperCase());
        } else {
            category.setSkuPrefix(null);
        }
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }

    public boolean isDuplicateName(String name, Long id) {
        if (id == null) {
            return categoryRepository.existsByName(name);
        }
        return categoryRepository.existsByNameAndIdNot(name, id);
    }

    public List<Category> searchCategories(String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return categoryRepository.findByNameContainingIgnoreCase(keyword);
        }
        return findAll();
    }
}
