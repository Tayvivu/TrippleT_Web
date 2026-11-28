package com.triplet.shop.controller.shop;

import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.User;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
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

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(CartService cartService, OrderService orderService, UserService userService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String checkoutPage(Authentication auth, Model model, RedirectAttributes ra) {
        if (cartService.isEmpty()) {
            ra.addFlashAttribute("error", "Giỏ hàng đang trống. Vui lòng chọn sản phẩm trước khi thanh toán.");
            return "redirect:/cart";
        }
        User user = currentUser(auth);
        boolean member = user != null;
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        if (items.isEmpty()) {
            ra.addFlashAttribute("error", "Không có sản phẩm khả dụng trong giỏ hàng.");
            return "redirect:/cart";
        }
        BigDecimal subtotal = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = orderService.getDeliveryFee();

        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("total", subtotal.add(deliveryFee));
        model.addAttribute("customerName", user != null ? user.getName() : "");
        model.addAttribute("email", user != null ? user.getEmail() : "");
        model.addAttribute("phone", user != null && user.getPhone() != null ? user.getPhone() : "");
        model.addAttribute("address", user != null && user.getAddress() != null ? user.getAddress() : "");
        return "shop/checkout";
    }

    @PostMapping
    public String submitOrder(@RequestParam String customerName,
                              @RequestParam(required = false) String email,
                              @RequestParam String phone,
                              @RequestParam String address,
                              Authentication auth,
                              RedirectAttributes ra) {
        User user = currentUser(auth);
        String resolvedEmail = (email != null && !email.isBlank())
                ? email.trim()
                : (user != null ? user.getEmail() : "");

        try {
            Order order = orderService.placeOrder(user, customerName, resolvedEmail, phone, address, cartService);
            ra.addFlashAttribute("success", "Đặt hàng thành công! Mã đơn: " + order.getReference());
            return "redirect:/checkout/confirmation/" + order.getReference();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/confirmation/{ref}")
    public String confirmation(@PathVariable String ref, Model model) {
        Order order = orderService.findByReference(ref)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng."));
        model.addAttribute("order", order);
        return "shop/order-confirmation";
    }

    private User currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userService.findByEmail(auth.getName()).orElse(null);
    }
}
