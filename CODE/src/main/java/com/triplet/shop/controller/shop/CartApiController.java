package com.triplet.shop.controller.shop;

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
        CartPayload p = parsePayload(req);
        int qty = p.qty() == null ? 1 : p.qty();
        if (p.productId() == null || qty <= 0) {
            return ResponseEntity.badRequest().body(errorResponse("Dữ liệu sản phẩm hoặc số lượng không hợp lệ.", auth));
        }
        Product product = productService.findById(p.productId())
                .filter(pr -> pr.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        if (product == null) {
            return ResponseEntity.badRequest().body(errorResponse("Sản phẩm không tồn tại hoặc đã ngừng bán.", auth));
        }
        int requestedTotal = cartService.getTotalQuantityForProduct(p.productId()) + qty;
        if (requestedTotal > product.getStock()) {
            return ResponseEntity.badRequest().body(
                    errorResponse("Sản phẩm chỉ còn " + product.getStock() + " trong kho.", auth));
        }
        String size = CartService.normalizeSize(p.size());
        cartService.add(p.productId(), size, qty);
        return ResponseEntity.ok(okResponse("Đã thêm vào giỏ hàng.", p.productId(), size, auth));
    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> update(HttpServletRequest req, Authentication auth) {
        CartPayload p = parsePayload(req);
        if (p.productId() == null || p.qty() == null) {
            return ResponseEntity.badRequest().body(errorResponse("Thiếu thông tin cập nhật giỏ hàng.", auth));
        }
        String size = CartService.normalizeSize(p.size());
        int qty = p.qty();
        if (qty <= 0) {
            cartService.remove(p.productId(), size);
            return ResponseEntity.ok(okResponse("Đã xóa sản phẩm khỏi giỏ hàng.", p.productId(), size, auth));
        }
        Product product = productService.findById(p.productId())
                .filter(pr -> pr.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        if (product == null) {
            cartService.remove(p.productId(), size);
            return ResponseEntity.badRequest().body(errorResponse("Sản phẩm không còn khả dụng.", auth));
        }
        int otherSizesQty = cartService.getTotalQuantityForProduct(p.productId())
                - cartService.getQuantity(p.productId(), size);
        if (otherSizesQty + qty > product.getStock()) {
            return ResponseEntity.badRequest().body(
                    errorResponse("Số lượng vượt quá tồn kho (" + product.getStock() + ").", auth));
        }
        cartService.update(p.productId(), size, qty);
        return ResponseEntity.ok(okResponse("Đã cập nhật giỏ hàng.", p.productId(), size, auth));
    }

    @PostMapping("/remove")
    public ResponseEntity<Map<String, Object>> remove(HttpServletRequest req, Authentication auth) {
        CartPayload p = parsePayload(req);
        if (p.productId() == null) {
            return ResponseEntity.badRequest().body(errorResponse("Thiếu mã sản phẩm.", auth));
        }
        String size = CartService.normalizeSize(p.size());
        cartService.remove(p.productId(), size);
        return ResponseEntity.ok(okResponse("Đã xóa sản phẩm khỏi giỏ hàng.", p.productId(), size, auth));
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
        return res;
    }

    private CartPayload parsePayload(HttpServletRequest req) {
        String ct = req.getContentType();
        if (ct != null && ct.toLowerCase().contains("application/json")) {
            try {
                return objectMapper.readValue(req.getInputStream(), CartPayload.class);
            } catch (IOException ignored) {
                return new CartPayload(null, "M", null);
            }
        }
        Long productId = parseLong(req.getParameter("productId"));
        String size = req.getParameter("size");
        Integer qty = parseInt(req.getParameter("qty"));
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

    private record CartPayload(Long productId, String size, Integer qty) {}
}
