package com.hardwaremanagement.controller;

import com.hardwaremanagement.model.Category;
import com.hardwaremanagement.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("categories", categoryService.searchCategories(keyword));
        model.addAttribute("keyword", keyword);
        return "categories/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping("/add")
    public String addCategory(@Valid @ModelAttribute Category category, BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        if (categoryService.isDuplicateName(category.getName(), null)) {
            result.rejectValue("name", "error.category", "Category name already exists");
            return "categories/form";
        }
        try {
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Category added successfully");
        } catch (Exception e) {
            result.rejectValue("name", "error.category", "Could not save category. It might already exist.");
            return "categories/form";
        }
        return "redirect:/categories";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id)));
        return "categories/form";
    }

    @PostMapping("/edit/{id}")
    public String editCategory(@PathVariable Long id, @Valid @ModelAttribute Category category,
                               BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        if (categoryService.isDuplicateName(category.getName(), id)) {
            result.rejectValue("name", "error.category", "Category name already exists");
            return "categories/form";
        }
        try {
            category.setId(id);
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully");
        } catch (Exception e) {
            result.rejectValue("name", "error.category", "Could not update category. The name might already be in use.");
            return "categories/form";
        }
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete category with associated products");
        }
        return "redirect:/categories";
    }
}
