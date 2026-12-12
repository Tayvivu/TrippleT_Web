package com.triplet.shop.controller.shop;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.dto.CartView;
import com.triplet.shop.dto.CheckoutForm;
import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.User;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.CouponService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import java.math.BigDecimal;
import java.util.*;

@Controller
public class CheckoutController {

    public static final String PLACED_ORDERS_SESSION_KEY = "PLACED_ORDER_REFS";
    public static final String LAST_CHECKOUT_REF_KEY = "LAST_CHECKOUT_REF";
    public static final String LAST_CHECKOUT_AT_KEY = "LAST_CHECKOUT_AT";
    private static final long DOUBLE_SUBMIT_WINDOW_MS = 10_000L;

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;
    private final CouponService couponService;

    public CheckoutController(CartService cartService,
                              OrderService orderService,
                              UserService userService,
                              CouponService couponService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
        this.couponService = couponService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(@RequestParam(required = false) String couponCode,
                               Authentication auth,
                               Model model) {
        User user = currentUser(auth);
        CheckoutForm form = new CheckoutForm();
        if (user != null) {
            form.setCustomerName(user.getName());
            form.setEmail(user.getEmail());
            form.setPhone(user.getPhone() != null ? user.getPhone() : "");
            form.setAddress(user.getAddress() != null ? user.getAddress() : "");
        }
        if (couponCode != null && !couponCode.isBlank()) {
            form.setCouponCode(couponCode.trim().toUpperCase(Locale.ROOT));
        }

        populateCheckoutModel(model, user != null, form.getCouponCode(), true);
        model.addAttribute("checkoutForm", form);
        return "shop/checkout";
    }

    @PostMapping("/checkout")
    public String submitOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                              BindingResult bindingResult,
                              Authentication auth,
                              HttpSession session,
                              Model model,
                              RedirectAttributes ra) {
        User user = currentUser(auth);
        if (bindingResult.hasErrors()) {
            populateCheckoutModel(model, user != null, form.getCouponCode(), false);
            return "shop/checkout";
        }

        Object mutex = WebUtils.getSessionMutex(session);
        synchronized (mutex) {
            if (cartService.isEmpty()) {
                String recentRef = recentPlacedOrderRef(session);
                if (recentRef != null) {
                    return "redirect:/checkout/confirmation/" + recentRef;
                }
            }
            try {
                Order order = orderService.placeOrder(
                        user,
                        form.getCustomerName(),
                        form.getEmail(),
                        form.getPhone(),
                        form.getAddress(),
                        form.getCouponCode(),
                        cartService);

                recordOrderInSession(session, order.getReference());
                ra.addFlashAttribute("successMessage", "Order placed successfully! Reference: " + order.getReference());
                ra.addFlashAttribute("success", "Order placed successfully! Reference: " + order.getReference());
                return "redirect:/checkout/confirmation/" + order.getReference();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                model.addAttribute("checkoutError", ex.getMessage());
                model.addAttribute("errorMessage", ex.getMessage());
                populateCheckoutModel(model, user != null, form.getCouponCode(), false);
                return "shop/checkout";
            }
        }
    }

    @GetMapping("/checkout/confirmation/{ref}")
    public String confirmation(@PathVariable String ref,
                               Authentication auth,
                               HttpServletRequest request,
                               Model model) {
        Order order = orderService.findByReference(ref)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));

        if (!canViewConfirmation(order, auth, request.getSession(false))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to view this order.");
        }

        model.addAttribute("order", order);
        return "shop/order-confirmation";
    }

    @PostMapping(value = "/api/checkout/apply-coupon", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> applyCouponJson(
            @RequestBody(required = false) CouponApplyPayload payload,
            @RequestParam(required = false) String couponCode,
            Authentication auth) {
        String code = (payload != null && payload.couponCode() != null) ? payload.couponCode() : couponCode;
        boolean member = isAuthenticated(auth);
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        if (items.isEmpty()) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("message", "Your cart is empty.");
            return ResponseEntity.badRequest().body(err);
        }

        BigDecimal subtotal = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = orderService.getDeliveryFee();
        try {
            CouponService.AppliedCoupon applied = couponService.apply(code, subtotal);
            CartView view = CartView.of(items, applied.discount(), deliveryFee);
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("success", true);
            res.put("message", applied.code() != null ? "Coupon applied." : "Coupon cleared.");
            res.put("couponCode", applied.code());
            res.put("subtotal", view.subtotal());
            res.put("discount", view.discount());
            res.put("deliveryFee", view.deliveryFee());
            res.put("total", view.total());
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException ex) {
            CartView view = CartView.of(items, BigDecimal.ZERO, deliveryFee);
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("success", false);
            err.put("message", ex.getMessage());
            err.put("couponCode", null);
            err.put("subtotal", view.subtotal());
            err.put("discount", BigDecimal.ZERO);
            err.put("deliveryFee", view.deliveryFee());
            err.put("total", view.total());
            return ResponseEntity.badRequest().body(err);
        }
    }

    private void populateCheckoutModel(Model model, boolean member, String couponCode, boolean reportCouponError) {
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        BigDecimal subtotal = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = BigDecimal.ZERO;

        if (!items.isEmpty() && couponCode != null && !couponCode.isBlank()) {
            try {
                discount = couponService.apply(couponCode, subtotal).discount();
            } catch (IllegalArgumentException ex) {
                if (reportCouponError) {
                    model.addAttribute("checkoutError", ex.getMessage());
                    model.addAttribute("errorMessage", ex.getMessage());
                }
            }
        }

        CartView cart = CartView.of(items, discount, orderService.getDeliveryFee());
        model.addAttribute("cart", cart);
        model.addAttribute("cartItems", cart.items());
        model.addAttribute("subtotal", cart.subtotal());
        model.addAttribute("discount", cart.discount());
        model.addAttribute("deliveryFee", cart.deliveryFee());
        model.addAttribute("total", cart.total());
    }

    @SuppressWarnings("unchecked")
    private void recordOrderInSession(HttpSession session, String reference) {
        if (session == null || reference == null) return;
        Object existing = session.getAttribute(PLACED_ORDERS_SESSION_KEY);
        Set<String> refs = (existing instanceof Set<?>)
                ? new HashSet<>((Set<String>) existing)
                : new HashSet<>();
        refs.add(reference);
        session.setAttribute(PLACED_ORDERS_SESSION_KEY, refs);
        session.setAttribute(LAST_CHECKOUT_REF_KEY, reference);
        session.setAttribute(LAST_CHECKOUT_AT_KEY, System.currentTimeMillis());
    }

    private String recentPlacedOrderRef(HttpSession session) {
        if (session == null) return null;
        Object refObj = session.getAttribute(LAST_CHECKOUT_REF_KEY);
        Object atObj = session.getAttribute(LAST_CHECKOUT_AT_KEY);
        if (refObj instanceof String ref && atObj instanceof Long at
                && (System.currentTimeMillis() - at) <= DOUBLE_SUBMIT_WINDOW_MS) {
            return ref;
        }
        return null;
    }

    private boolean canViewConfirmation(Order order, Authentication auth, HttpSession session) {
        if (session != null) {
            Object attr = session.getAttribute(PLACED_ORDERS_SESSION_KEY);
            if (attr instanceof Set<?> refs && refs.contains(order.getReference())) {
                return true;
            }
        }
        if (isAuthenticated(auth)) {
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (isAdmin) {
                return true;
            }
            if (order.getUser() != null && order.getUser().getEmail().equalsIgnoreCase(auth.getName())) {
                return true;
            }
        }
        return false;
    }

    private User currentUser(Authentication auth) {
        if (!isAuthenticated(auth)) {
            return null;
        }
        return userService.findByEmail(auth.getName()).orElse(null);
    }

    private static boolean isAuthenticated(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CouponApplyPayload(String couponCode) {}
}
