package com.triplet.shop.controller.shop;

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
import java.util.Arrays;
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
                       Model model) {
        List<Product> products = productService.browseActive(q, category, minPrice, maxPrice, sort);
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm."));

        boolean member = auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
        List<String> sizes = Arrays.stream((product.getSizes() == null ? "S,M,L,XL" : product.getSizes()).split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        model.addAttribute("product", product);
        model.addAttribute("displayPrice", pricingService.unitPrice(product, member));
        model.addAttribute("sizes", sizes);
        return "shop/product-detail";
    }
}
