package com.triplet.shop.controller.admin;

import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CategoryService;
import com.triplet.shop.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ProductStatus.values());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findWithCategoryById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm."));
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("statuses", ProductStatus.values());
        return "admin/product-form";
    }

    @PostMapping
    public String save(@ModelAttribute Product product,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) MultipartFile imageFile,
                       RedirectAttributes ra) {
        try {
            Long resolvedCategoryId = (categoryId != null)
                    ? categoryId
                    : (product.getCategory() != null ? product.getCategory().getId() : null);
            productService.save(product, resolvedCategoryId, imageFile);
            ra.addFlashAttribute("success", "Đã lưu sản phẩm.");
        } catch (IllegalArgumentException | IOException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Product updated = productService.toggleStatus(id);
            ra.addFlashAttribute("success", "Đã chuyển trạng thái sản phẩm sang " + updated.getStatus() + ".");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            boolean deleted = productService.deleteOrHide(id);
            if (deleted) {
                ra.addFlashAttribute("success", "Đã xóa sản phẩm.");
            } else {
                ra.addFlashAttribute("error", "Sản phẩm đã có trong đơn hàng nên đã chuyển sang trạng thái ẨN (HIDDEN).");
            }
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/products";
    }
}
