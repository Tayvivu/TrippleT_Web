package com.triplet.shop.controller.shop;

import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.dto.CartView;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.ProductService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;
    private final OrderService orderService;
    private final CartApiController cartApiController;

    public CartController(CartService cartService,
                          ProductService productService,
                          OrderService orderService,
                          CartApiController cartApiController) {
        this.cartService = cartService;
        this.productService = productService;
        this.orderService = orderService;
        this.cartApiController = cartApiController;
    }

    @GetMapping
    public String viewCart(Authentication auth, Model model) {
        boolean member = isMember(auth);
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        CartView cart = CartView.of(items, BigDecimal.ZERO, orderService.getDeliveryFee());

        model.addAttribute("cart", cart);
        model.addAttribute("cartItems", cart.items());
        model.addAttribute("subtotal", cart.subtotal());
        model.addAttribute("deliveryFee", cart.deliveryFee());
        model.addAttribute("total", cart.total());
        return "shop/cart";
    }

    @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addJson(@RequestBody(required = false) CartApiController.CartPayload payload,
                                                       Authentication auth) {
        return cartApiController.handleAdd(payload, auth);
    }

    @PostMapping(value = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateJson(@RequestBody(required = false) CartApiController.CartPayload payload,
                                                          Authentication auth) {
        return cartApiController.handleUpdate(payload, auth);
    }

    @PostMapping(value = "/remove", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeJson(@RequestBody(required = false) CartApiController.CartPayload payload,
                                                          Authentication auth) {
        return cartApiController.handleRemove(payload, auth);
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "M") String size,
                      @RequestParam(defaultValue = "1") int qty,
                      RedirectAttributes ra) {
        if (qty <= 0) {
            ra.addFlashAttribute("error", "Quantity must be greater than 0.");
            return "redirect:/cart";
        }
        Product product = productService.findById(productId)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        if (product == null) {
            ra.addFlashAttribute("error", "Product not found or unavailable.");
            return "redirect:/products";
        }
        String normalizedSize = CartService.normalizeSize(size);
        if (!ProductService.isValidSize(product, normalizedSize)) {
            ra.addFlashAttribute("error", "Invalid size selected.");
            return "redirect:/products/" + product.getSlug();
        }
        int requestedTotal = cartService.getTotalQuantityForProduct(productId) + qty;
        if (requestedTotal > product.getStock()) {
            ra.addFlashAttribute("error", "Only " + product.getStock() + " left in stock.");
            return "redirect:/products/" + product.getSlug();
        }
        cartService.add(productId, normalizedSize, qty);
        ra.addFlashAttribute("success", "Added '" + product.getName() + "' (Size " + normalizedSize + ") to cart.");
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long productId,
                         @RequestParam(defaultValue = "M") String size,
                         @RequestParam int qty,
                         RedirectAttributes ra) {
        String normalizedSize = CartService.normalizeSize(size);
        if (qty <= 0) {
            cartService.remove(productId, normalizedSize);
            ra.addFlashAttribute("success", "Item removed from cart.");
            return "redirect:/cart";
        }
        Product product = productService.findById(productId).orElse(null);
        if (product == null || product.getStatus() != ProductStatus.ACTIVE) {
            cartService.remove(productId, normalizedSize);
            ra.addFlashAttribute("error", "Product is no longer available.");
            return "redirect:/cart";
        }
        if (!ProductService.isValidSize(product, normalizedSize)) {
            ra.addFlashAttribute("error", "Invalid size selected.");
            return "redirect:/cart";
        }
        int otherSizesQty = cartService.getTotalQuantityForProduct(productId) - cartService.getQuantity(productId, normalizedSize);
        if (otherSizesQty + qty > product.getStock()) {
            ra.addFlashAttribute("error", "Quantity exceeds available stock (" + product.getStock() + ").");
            return "redirect:/cart";
        }
        cartService.update(productId, normalizedSize, qty);
        ra.addFlashAttribute("success", "Cart updated.");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long productId,
                         @RequestParam(defaultValue = "M") String size,
                         RedirectAttributes ra) {
        cartService.remove(productId, size);
        ra.addFlashAttribute("success", "Item removed from cart.");
        return "redirect:/cart";
    }

    private static boolean isMember(Authentication auth) {
        return auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
    }
}
