package com.triplet.shop.controller.shop;

import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.ProductService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;
    private final OrderService orderService;

    public CartController(CartService cartService, ProductService productService, OrderService orderService) {
        this.cartService = cartService;
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping
    public String viewCart(Authentication auth, Model model) {
        boolean member = isMember(auth);
        List<CartItemView> items = orderService.buildCartView(cartService, member);
        BigDecimal subtotal = items.stream()
                .map(CartItemView::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deliveryFee = items.isEmpty() ? BigDecimal.ZERO : orderService.getDeliveryFee();

        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("total", subtotal.add(deliveryFee));
        return "shop/cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "M") String size,
                      @RequestParam(defaultValue = "1") int qty,
                      RedirectAttributes ra) {
        if (qty <= 0) {
            ra.addFlashAttribute("error", "Số lượng phải lớn hơn 0.");
            return "redirect:/cart";
        }
        Product product = productService.findById(productId)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElse(null);
        if (product == null) {
            ra.addFlashAttribute("error", "Sản phẩm không tồn tại hoặc đã ngừng bán.");
            return "redirect:/products";
        }
        int requestedTotal = cartService.getTotalQuantityForProduct(productId) + qty;
        if (requestedTotal > product.getStock()) {
            ra.addFlashAttribute("error", "Sản phẩm chỉ còn " + product.getStock() + " sản phẩm trong kho.");
            return "redirect:/products/" + product.getSlug();
        }
        cartService.add(productId, size, qty);
        ra.addFlashAttribute("success", "Đã thêm '" + product.getName() + "' (Size " + CartService.normalizeSize(size) + ") vào giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long productId,
                         @RequestParam(defaultValue = "M") String size,
                         @RequestParam int qty,
                         RedirectAttributes ra) {
        if (qty <= 0) {
            cartService.remove(productId, size);
            ra.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng.");
            return "redirect:/cart";
        }
        Product product = productService.findById(productId).orElse(null);
        if (product == null || product.getStatus() != ProductStatus.ACTIVE) {
            cartService.remove(productId, size);
            ra.addFlashAttribute("error", "Sản phẩm không còn khả dụng.");
            return "redirect:/cart";
        }
        int otherSizesQty = cartService.getTotalQuantityForProduct(productId) - cartService.getQuantity(productId, size);
        if (otherSizesQty + qty > product.getStock()) {
            ra.addFlashAttribute("error", "Số lượng vượt quá tồn kho (" + product.getStock() + ").");
            return "redirect:/cart";
        }
        cartService.update(productId, size, qty);
        ra.addFlashAttribute("success", "Đã cập nhật số lượng.");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long productId,
                         @RequestParam(defaultValue = "M") String size,
                         RedirectAttributes ra) {
        cartService.remove(productId, size);
        ra.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return "redirect:/cart";
    }

    private static boolean isMember(Authentication auth) {
        return auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
    }
}
