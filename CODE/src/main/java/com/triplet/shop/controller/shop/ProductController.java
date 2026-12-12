package com.triplet.shop.controller.shop;

import com.triplet.shop.dto.ProductCardDto;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.service.CategoryService;
import com.triplet.shop.service.PricingService;
import com.triplet.shop.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final PricingService pricingService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             PricingService pricingService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.pricingService = pricingService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) BigDecimal minPrice,
                       @RequestParam(required = false) BigDecimal maxPrice,
                       @RequestParam(required = false, defaultValue = "newest") String sort,
                       Authentication auth,
                       Model model) {
        boolean member = isMember(auth);
        List<ProductCardDto> products = productService.browseActive(q, category, minPrice, maxPrice, sort).stream()
                .map(p -> toCard(p, member))
                .toList();

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sort", sort);
        return "shop/products";
    }

    @GetMapping("/{slug}")
    public String detail(@PathVariable String slug, Authentication auth, Model model) {
        Product product = productService.getBySlug(slug)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));

        boolean member = isMember(auth);
        List<String> sizes = ProductService.parseSizes(product);
        List<ProductCardDto> related = productService.findRelated(product).stream()
                .map(p -> toCard(p, member))
                .toList();

        model.addAttribute("product", product);
        model.addAttribute("displayPrice", pricingService.unitPrice(product, member));
        model.addAttribute("sizes", sizes);
        model.addAttribute("related", related);
        return "shop/product-detail";
    }

    private ProductCardDto toCard(Product p, boolean member) {
        return new ProductCardDto(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getImagePath(),
                pricingService.unitPrice(p, member)
        );
    }

    private static boolean isMember(Authentication auth) {
        return auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
    }
}
