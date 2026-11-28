package com.triplet.shop.controller.shop;

import com.triplet.shop.dto.ProductCardDto;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.repository.ProductRepository;
import com.triplet.shop.service.PricingService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final ProductRepository products;
    private final PricingService pricing;

    public HomeController(ProductRepository products, PricingService pricing) {
        this.products = products;
        this.pricing = pricing;
    }

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        boolean member = auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);

        List<ProductCardDto> cards = products.findByStatus(ProductStatus.ACTIVE).stream()
                .map(p -> new ProductCardDto(p.getId(), p.getName(), p.getSlug(),
                        p.getImagePath(), pricing.unitPrice(p, member)))
                .toList();

        model.addAttribute("products", cards);
        return "shop/home";
    }

    @GetMapping("/login")
    public String login() {
        return "shop/login";
    }
}
