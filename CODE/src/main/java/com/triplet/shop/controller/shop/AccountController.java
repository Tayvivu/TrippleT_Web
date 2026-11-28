package com.triplet.shop.controller.shop;

import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.User;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserService userService;
    private final OrderService orderService;

    public AccountController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = requireUser(auth);
        model.addAttribute("user", user);
        return "shop/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication auth,
                                @RequestParam String name,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                RedirectAttributes ra) {
        try {
            userService.updateProfile(auth.getName(), name, phone, address);
            ra.addFlashAttribute("success", "Đã cập nhật thông tin tài khoản.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/account/profile";
    }

    @GetMapping("/orders")
    public String orders(Authentication auth, Model model) {
        User user = requireUser(auth);
        model.addAttribute("orders", orderService.findByUser(user.getId()));
        return "shop/orders";
    }

    @GetMapping("/orders/{ref}")
    public String orderDetail(@PathVariable String ref, Authentication auth, Model model) {
        Order order = orderService.findByReference(ref)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng."));
        if (order.getUser() == null || !order.getUser().getEmail().equalsIgnoreCase(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem đơn hàng này.");
        }
        model.addAttribute("order", order);
        return "shop/order-detail";
    }

    private User requireUser(Authentication auth) {
        return userService.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản."));
    }
}
