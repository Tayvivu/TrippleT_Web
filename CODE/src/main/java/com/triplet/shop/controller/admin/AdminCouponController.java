package com.triplet.shop.controller.admin;

import com.triplet.shop.dto.CouponForm;
import com.triplet.shop.entity.Coupon;
import com.triplet.shop.entity.CouponType;
import com.triplet.shop.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/coupons")
public class AdminCouponController {

    private final CouponService couponService;

    public AdminCouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("coupons", couponService.findAll());
        model.addAttribute("couponTypes", CouponType.values());
        CouponForm form = (editId != null)
                ? couponService.findById(editId).map(CouponForm::fromEntity).orElse(new CouponForm())
                : new CouponForm();
        model.addAttribute("couponForm", form);
        return "admin/coupons";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("couponForm") CouponForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("coupons", couponService.findAll());
            model.addAttribute("couponTypes", CouponType.values());
            return "admin/coupons";
        }
        try {
            couponService.save(form);
            ra.addFlashAttribute("successMessage", "Coupon saved.");
            return "redirect:/admin/coupons";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("coupons", couponService.findAll());
            model.addAttribute("couponTypes", CouponType.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/coupons";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Coupon updated = couponService.toggleActive(id);
            ra.addFlashAttribute("successMessage",
                    "Coupon " + updated.getCode() + " is now " + (updated.isActive() ? "active" : "inactive") + ".");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/coupons";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            couponService.delete(id);
            ra.addFlashAttribute("successMessage", "Coupon deleted.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/coupons";
    }
}
