package com.triplet.shop.controller.admin;

import com.triplet.shop.dto.ProductForm;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CategoryService;
import com.triplet.shop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) ProductStatus status,
                       Model model) {
        model.addAttribute("products", productService.searchAdmin(q, categoryId, status));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ProductStatus.values());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findWithCategoryById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        model.addAttribute("productForm", ProductForm.fromEntity(product));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ProductStatus.values());
        return "admin/product-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("productForm") ProductForm form,
                         BindingResult bindingResult,
                         @RequestParam(required = false) MultipartFile imageFile,
                         Model model,
                         RedirectAttributes ra) {
        return saveInternal(form, bindingResult, imageFile, model, ra);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("productForm") ProductForm form,
                         BindingResult bindingResult,
                         @RequestParam(required = false) MultipartFile imageFile,
                         Model model,
                         RedirectAttributes ra) {
        form.setId(id);
        return saveInternal(form, bindingResult, imageFile, model, ra);
    }

    private String saveInternal(ProductForm form,
                                BindingResult bindingResult,
                                MultipartFile imageFile,
                                Model model,
                                RedirectAttributes ra) {
        if (form.getGuestPrice() != null && form.getMemberPrice() != null
                && form.getMemberPrice().compareTo(form.getGuestPrice()) > 0) {
            bindingResult.rejectValue("memberPrice", "price.invalid",
                    "Member price must be less than or equal to guest price.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("statuses", ProductStatus.values());
            return "admin/product-form";
        }
        try {
            productService.save(form.toProductEntity(), form.getCategoryId(), imageFile);
            ra.addFlashAttribute("successMessage", "Product saved.");
            ra.addFlashAttribute("success", "Product saved.");
            return "redirect:/admin/products";
        } catch (IllegalArgumentException | IOException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("statuses", ProductStatus.values());
            return "admin/product-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Product updated = productService.toggleStatus(id);
            ra.addFlashAttribute("successMessage", "Product status changed to " + updated.getStatus() + ".");
            ra.addFlashAttribute("success", "Product status changed to " + updated.getStatus() + ".");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            boolean deleted = productService.deleteOrHide(id);
            if (deleted) {
                ra.addFlashAttribute("successMessage", "Product deleted.");
                ra.addFlashAttribute("success", "Product deleted.");
            } else {
                ra.addFlashAttribute("errorMessage", "Product exists in orders and was hidden (HIDDEN) instead.");
                ra.addFlashAttribute("error", "Product exists in orders and was hidden (HIDDEN) instead.");
            }
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/products";
    }
}
