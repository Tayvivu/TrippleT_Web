package com.triplet.shop.controller.admin;

import com.triplet.shop.entity.User;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    private final UserService userService;
    private final OrderService orderService;

    public AdminCustomerController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", userService.findAllCustomers());
        model.addAttribute("orderCounts", orderService.countOrdersByUser());
        return "admin/customers";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            User updated = userService.toggleCustomerActive(id, auth != null ? auth.getName() : null);
            ra.addFlashAttribute("successMessage",
                    "Customer " + updated.getEmail() + " is now " + (updated.isActive() ? "active" : "disabled") + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/customers";
    }
}
