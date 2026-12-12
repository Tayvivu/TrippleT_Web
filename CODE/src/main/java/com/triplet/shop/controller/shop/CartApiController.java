package com.triplet.shop.controller.shop;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartApiController {

    private final CartService cartService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public CartApiController(CartService cartService,
                             ProductService productService,
                             OrderService orderService,
                             ObjectMapper objectMapper) {
        this.cartService = cartService;
        this.productService = productService;
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> add(HttpServletRequest req, Authentication auth) {
        return handleAdd(parsePayload(req), auth);
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> update(HttpServletRequest req, Authentication auth) {
        return handleUpdate(parsePayload(req), auth);
    }

    @PostMapping("/remove")
    public ResponseEntity<Map<String, Object>> remove(HttpServletRequest req, Authentication auth) {
        return handleRemove(parsePayload(req), auth);
    }

    public ResponseEntity<Map<String, Object>> handleAdd(CartPayload p, Authentication auth) {
        if (p == null || p.productId() == null) {
            return ResponseEntity.badRequest().body(errorResponse("Invalid product or quantity.", auth));
        }
        int qty = p.qty() == null ? 1 : p.qty();
        if (qty <= 0) {
            return ResponseEntity.badRequest().body(errorResponse("Quantity must be greater than 0.", auth));
        }
        Product product = productService.findById(p.productId())
                .filter(pr -> pr.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        if (product == null) {
            return ResponseEntity.badRequest().body(errorResponse("Product not found or unavailable.", auth));
        }
        String size = CartService.normalizeSize(p.size());
        if (!ProductService.isValidSize(product, size)) {
            return ResponseEntity.badRequest().body(errorResponse("Invalid size for this product.", auth));
        }
        int requestedTotal = cartService.getTotalQuantityForProduct(p.productId()) + qty;
        if (requestedTotal > product.getStock()) {
            return ResponseEntity.badRequest().body(
                    errorResponse("Only " + product.getStock() + " left in stock.", auth));
        }
        cartService.add(p.productId(), size, qty);
        return ResponseEntity.ok(okResponse("Added to cart.", p.productId(), size, auth));
    }

    public ResponseEntity<Map<String, Object>> handleUpdate(CartPayload p, Authentication auth) {
        if (p == null || p.productId() == null || p.qty() == null) {
            return ResponseEntity.badRequest().body(errorResponse("Missing cart update data.", auth));
        }
        int qty = p.qty();
        if (qty <= 0) {
            return ResponseEntity.badRequest().body(errorResponse("Quantity must be greater than 0.", auth));
        }
        Product product = productService.findById(p.productId())
                .filter(pr -> pr.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        String size = CartService.normalizeSize(p.size());
        if (product == null) {
            cartService.remove(p.productId(), size);
            return ResponseEntity.badRequest().body(errorResponse("Product is no longer available.", auth));
        }
        if (!ProductService.isValidSize(product, size)) {
            return ResponseEntity.badRequest().body(errorResponse("Invalid size for this product.", auth));
        }
        int otherSizesQty = cartService.getTotalQuantityForProduct(p.productId())
                - cartService.getQuantity(p.productId(), size);
        if (otherSizesQty + qty > product.getStock()) {
            return ResponseEntity.badRequest().body(
                    errorResponse("Quantity exceeds available stock (" + product.getStock() + ").", auth));
        }
        cartService.update(p.productId(), size, qty);
        return ResponseEntity.ok(okResponse("Cart updated.", p.productId(), size, auth));
    }

    public ResponseEntity<Map<String, Object>> handleRemove(CartPayload p, Authentication auth) {
        if (p == null || p.productId() == null) {
            return ResponseEntity.badRequest().body(errorResponse("Missing product ID.", auth));
        }
        String size = CartService.normalizeSize(p.size());
        cartService.remove(p.productId(), size);
        return ResponseEntity.ok(okResponse("Item removed from cart.", p.productId(), size, auth));
    }

    private Map<String, Object> okResponse(String message, Long productId, String size, Authentication auth) {
        boolean member = isMember(auth);
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        BigDecimal subtotal = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = items.isEmpty() ? BigDecimal.ZERO : orderService.getDeliveryFee();
        BigDecimal lineTotal = items.stream()
                .filter(i -> i.productId().equals(productId) && i.size().equals(size))
                .map(CartItemView::lineTotal)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("success", true);
        res.put("message", message);
        res.put("cartCount", cartService.count());
        res.put("subtotal", subtotal);
        res.put("deliveryFee", deliveryFee);
        res.put("total", subtotal.add(deliveryFee));
        res.put("lineTotal", lineTotal);
        res.put("items", items);
        res.put("error", null);
        return res;
    }

    private Map<String, Object> errorResponse(String error, Authentication auth) {
        boolean member = isMember(auth);
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        BigDecimal subtotal = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = items.isEmpty() ? BigDecimal.ZERO : orderService.getDeliveryFee();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", false);
        res.put("success", false);
        res.put("message", error);
        res.put("error", error);
        res.put("cartCount", cartService.count());
        res.put("subtotal", subtotal);
        res.put("deliveryFee", deliveryFee);
        res.put("total", subtotal.add(deliveryFee));
        res.put("items", items);
        return res;
    }

    private CartPayload parsePayload(HttpServletRequest req) {
        String ct = req.getContentType();
        if (ct != null && ct.toLowerCase().contains("application/json")) {
            try {
                return objectMapper.readValue(req.getInputStream(), CartPayload.class);
            } catch (IOException ignored) {
                return new CartPayload(null, null, null);
            }
        }
        Long productId = parseLong(req.getParameter("productId"));
        String size = req.getParameter("size");
        Integer qty = parseInt(req.getParameter("qty"));
        if (qty == null) {
            qty = parseInt(req.getParameter("quantity"));
        }
        return new CartPayload(productId, size, qty);
    }

    private static Long parseLong(String s) {
        try { return s == null || s.isBlank() ? null : Long.parseLong(s.trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private static Integer parseInt(String s) {
        try { return s == null || s.isBlank() ? null : Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private static boolean isMember(Authentication auth) {
        return auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CartPayload(
            Long productId,
            String size,
            @JsonAlias("quantity") Integer qty
    ) {}
}
