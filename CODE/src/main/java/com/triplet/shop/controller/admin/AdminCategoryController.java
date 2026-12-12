package com.triplet.shop.controller.admin;

import com.triplet.shop.dto.CategoryForm;
import com.triplet.shop.entity.Category;
import com.triplet.shop.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("categories", categoryService.findAll());
        CategoryForm form = new CategoryForm();
        if (editId != null) {
            categoryService.findById(editId).ifPresent(c -> {
                form.setId(c.getId());
                form.setName(c.getName());
                form.setSlug(c.getSlug());
            });
        }
        model.addAttribute("categoryForm", form);
        return "admin/categories";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "admin/categories";
        }
        try {
            Category category = new Category();
            category.setId(form.getId());
            category.setName(form.getName());
            category.setSlug(form.getSlug());
            categoryService.save(category);
            ra.addFlashAttribute("successMessage", "Category saved.");
            ra.addFlashAttribute("success", "Category saved.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/categories";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            categoryService.delete(id);
            ra.addFlashAttribute("successMessage", "Category deleted.");
            ra.addFlashAttribute("success", "Category deleted.");
        } catch (IllegalStateException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
