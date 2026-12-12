package com.triplet.shop;

import com.triplet.shop.config.SecurityConfig;
import com.triplet.shop.config.WebMvcConfig;
import com.triplet.shop.controller.admin.AdminCustomerController;
import com.triplet.shop.controller.admin.AdminDashboardController;
import com.triplet.shop.controller.shop.AccountController;
import com.triplet.shop.controller.shop.CartApiController;
import com.triplet.shop.controller.shop.CartController;
import com.triplet.shop.controller.shop.CheckoutController;
import com.triplet.shop.controller.shop.ProductController;
import com.triplet.shop.entity.*;
import com.triplet.shop.repository.*;
import com.triplet.shop.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        CheckoutController.class,
        AccountController.class,
        AdminDashboardController.class,
        AdminCustomerController.class,
        CartController.class,
        CartApiController.class,
        ProductController.class
})
@Import({SecurityConfig.class, WebMvcConfig.class})
class SecurityValidationTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private CartService cartService;
    @MockBean private OrderService orderService;
    @MockBean private UserService userService;
    @MockBean private CouponService couponService;
    @MockBean private ProductService productService;
    @MockBean private CategoryService categoryService;
    @MockBean private PricingService pricingService;
    @MockBean private OrderRepository orderRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private ProductRepository productRepository;
    @MockBean private CategoryRepository categoryRepository;

    private Order sampleOrder(String ref, String ownerEmail) {
        Order order = new Order();
        order.setId(1L);
        order.setReference(ref);
        order.setCustomerName("Nguyen Van A");
        order.setEmail(ownerEmail != null ? ownerEmail : "guest@example.com");
        order.setPhone("0901234567");
        order.setAddress("Q5 TP.HCM");
        order.setSubtotal(new BigDecimal("159000"));
        order.setDiscount(BigDecimal.ZERO);
        order.setDeliveryFee(new BigDecimal("20000"));
        order.setTotal(new BigDecimal("179000"));
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        if (ownerEmail != null) {
            User u = new User();
            u.setId(5L);
            u.setName("Owner");
            u.setEmail(ownerEmail);
            u.setRole(Role.CUSTOMER);
            order.setUser(u);
        }
        return order;
    }

    @Test
    void confirmationBlocksIdorForUnauthorizedGuestOrOtherUser() throws Exception {
        Order order = sampleOrder("TT-20260101-ABCD", "owner@triplet.local");
        when(orderService.findByReference("TT-20260101-ABCD")).thenReturn(Optional.of(order));

        // Anonymous without session ref -> 403
        mockMvc.perform(get("/checkout/confirmation/TT-20260101-ABCD"))
                .andExpect(status().isForbidden())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("https://fonts.googleapis.com")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'self'")));

        // Guest with matching session ref -> 200
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(CheckoutController.PLACED_ORDERS_SESSION_KEY, Set.of("TT-20260101-ABCD"));
        mockMvc.perform(get("/checkout/confirmation/TT-20260101-ABCD").session(session))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "other@triplet.local", roles = "CUSTOMER")
    void accountOrderDetailAndConfirmationBlockOtherCustomer() throws Exception {
        Order order = sampleOrder("TT-20260101-WXYZ", "owner@triplet.local");
        User other = new User();
        other.setId(6L);
        other.setName("Other");
        other.setEmail("other@triplet.local");
        other.setRole(Role.CUSTOMER);

        when(userService.findByEmail("other@triplet.local")).thenReturn(Optional.of(other));
        when(orderService.findByReference("TT-20260101-WXYZ")).thenReturn(Optional.of(order));

        mockMvc.perform(get("/checkout/confirmation/TT-20260101-WXYZ"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/account/orders/TT-20260101-WXYZ"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@triplet.local", roles = "ADMIN")
    void adminCanAccessConfirmationAndDashboard() throws Exception {
        Order order = sampleOrder("TT-20260101-ADMN", "owner@triplet.local");
        when(orderService.findByReference("TT-20260101-ADMN")).thenReturn(Optional.of(order));
        when(orderService.sumCompletedRevenue()).thenReturn(BigDecimal.ZERO);
        when(orderService.findRecent10()).thenReturn(List.of());

        mockMvc.perform(get("/checkout/confirmation/TT-20260101-ADMN"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "customer@triplet.local", roles = "CUSTOMER")
    void customerCannotAccessAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/customers")).andExpect(status().isForbidden());
    }

    @Test
    void unknownPathRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/internal-unmapped-path"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void csrfBlocksPostWithoutTokenAndAllowsWithToken() throws Exception {
        Product p = new Product();
        p.setId(1L);
        p.setName("Tee");
        p.setSlug("tee");
        p.setGuestPrice(new BigDecimal("100000"));
        p.setMemberPrice(new BigDecimal("90000"));
        p.setStock(10);
        p.setSizes("S,M,L");
        p.setStatus(ProductStatus.ACTIVE);

        when(productService.findById(1L)).thenReturn(Optional.of(p));
        when(orderService.buildCartView(any(), any(Boolean.class))).thenReturn(List.of());
        when(orderService.getDeliveryFee()).thenReturn(new BigDecimal("20000"));

        // Missing CSRF -> 403
        mockMvc.perform(post("/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"size\":\"M\",\"quantity\":1}"))
                .andExpect(status().isForbidden());

        // With CSRF + valid size -> 200 JSON with items array
        mockMvc.perform(post("/cart/add")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"size\":\"M\",\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.items").isArray());

        // With CSRF + invalid size not in product.sizes -> 400
        mockMvc.perform(post("/cart/add")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"size\":\"XXXL\",\"quantity\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void uploadRejectsFakeExtensionSvgAndAcceptsValidPng(@TempDir Path tempDir) throws Exception {
        ProductRepository prodRepo = mock(ProductRepository.class);
        CategoryRepository catRepo = mock(CategoryRepository.class);
        OrderItemRepository itemRepo = mock(OrderItemRepository.class);
        ProductService svc = new ProductService(prodRepo, catRepo, itemRepo, tempDir.toString());

        when(prodRepo.findBySlug(any())).thenReturn(Optional.empty());
        when(prodRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product p = new Product();
        p.setName("Test Product");
        p.setSlug("test-product");
        p.setGuestPrice(new BigDecimal("100000"));
        p.setMemberPrice(new BigDecimal("90000"));
        p.setStock(5);

        // SVG disguised as .jpg with image/jpeg Content-Type must be rejected by magic bytes
        MockMultipartFile fakeJpg = new MockMultipartFile(
                "imageFile", "evil.jpg", "image/jpeg",
                "<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>".getBytes());
        assertThrows(IllegalArgumentException.class, () -> svc.save(p, null, fakeJpg));

        // Oversized > 2MB file must be rejected
        byte[] tooBig = new byte[(int) ProductService.MAX_IMAGE_BYTES + 10];
        tooBig[0] = (byte) 0xFF; tooBig[1] = (byte) 0xD8; tooBig[2] = (byte) 0xFF;
        MockMultipartFile bigJpg = new MockMultipartFile("imageFile", "big.jpg", "image/jpeg", tooBig);
        assertThrows(IllegalArgumentException.class, () -> svc.save(p, null, bigJpg));

        // Valid PNG magic bytes accepted
        byte[] validPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        MockMultipartFile goodPng = new MockMultipartFile("imageFile", "ok.png", "image/png", validPng);
        Product saved = svc.save(p, null, goodPng);
        assertNotNull(saved.getImagePath());
        assertTrue(saved.getImagePath().startsWith("/uploads/"));
    }

    @Test
    void imagePathRejectsJavascriptAndDataSchemesAndMemberPriceExceedingGuest() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductService.validateImagePath("javascript:alert(1)"));
        assertThrows(IllegalArgumentException.class,
                () -> ProductService.validateImagePath("DATA:text/html,<script>alert(1)</script>"));
        assertThrows(IllegalArgumentException.class,
                () -> ProductService.validateImagePath("//evil.com/x.png"));
        assertEquals("/uploads/a.jpg", ProductService.validateImagePath("/uploads/a.jpg"));
        assertEquals("https://cdn.example.com/a.jpg", ProductService.validateImagePath("https://cdn.example.com/a.jpg"));

        ProductService svc = new ProductService(
                mock(ProductRepository.class), mock(CategoryRepository.class), mock(OrderItemRepository.class), "uploads");
        Product badPrice = new Product();
        badPrice.setName("Bad Price");
        badPrice.setSlug("bad-price");
        badPrice.setGuestPrice(new BigDecimal("100000"));
        badPrice.setMemberPrice(new BigDecimal("120000"));
        assertThrows(IllegalArgumentException.class, () -> svc.save(badPrice, null, null));
    }

    @Test
    void customUserDetailsServiceNormalizesEmailCaseAndWhitespace() {
        UserRepository repo = mock(UserRepository.class);
        User u = new User();
        u.setEmail("member@triplet.local");
        u.setPassword("$2a$10$hash");
        u.setRole(Role.CUSTOMER);
        u.setActive(true);
        when(repo.findByEmail("member@triplet.local")).thenReturn(Optional.of(u));

        CustomUserDetailsService uds = new CustomUserDetailsService(repo);
        UserDetails details = uds.loadUserByUsername("  MEMBER@TripleT.Local ");
        assertEquals("member@triplet.local", details.getUsername());
        assertTrue(details.isEnabled());
    }

    @Test
    void productDetailRendersEnabledSizeRadios() throws Exception {
        Product p = new Product();
        p.setId(1L);
        p.setName("Áo thun basic trắng");
        p.setSlug("ao-thun-basic-trang");
        p.setGuestPrice(new BigDecimal("159000"));
        p.setMemberPrice(new BigDecimal("139000"));
        p.setStock(50);
        p.setSizes("S,M,L,XL");
        p.setStatus(ProductStatus.ACTIVE);
        p.setImagePath("/images/products/tee-white.jpg");

        when(productService.getBySlug("ao-thun-basic-trang")).thenReturn(Optional.of(p));
        when(productService.findRelated(p)).thenReturn(List.of());
        when(pricingService.unitPrice(p, false)).thenReturn(new BigDecimal("159000"));

        mockMvc.perform(get("/products/ao-thun-basic-trang"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"S\" data-stock=\"50\"")))
                .andExpect(content().string(containsString("value=\"M\" data-stock=\"50\"")))
                .andExpect(content().string(containsString("value=\"L\" data-stock=\"50\"")))
                .andExpect(content().string(containsString("value=\"XL\" data-stock=\"50\"")))
                .andExpect(content().string(not(containsString("disabled=\"disabled\""))));
    }

    @Test
    void staticAssetReturnsPublicWeekCacheControlAndNoSniff() throws Exception {
        mockMvc.perform(get("/images/products/coat-charcoal.jpg"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("max-age=604800")))
                .andExpect(header().string("Cache-Control", containsString("public")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void checkoutDoubleSubmitGuardRedirectsToRecentConfirmation() throws Exception {
        when(cartService.isEmpty()).thenReturn(true);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(CheckoutController.LAST_CHECKOUT_REF_KEY, "TT-20261212-DUPE");
        session.setAttribute(CheckoutController.LAST_CHECKOUT_AT_KEY, System.currentTimeMillis());

        mockMvc.perform(post("/checkout")
                        .session(session)
                        .with(csrf())
                        .param("customerName", "Nguyen Van A")
                        .param("email", "guest@example.com")
                        .param("phone", "0901234567")
                        .param("address", "123 Le Loi, District 1, Ho Chi Minh City"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/checkout/confirmation/TT-20261212-DUPE"));

        verify(orderService, never()).placeOrder(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void orderAddressSupportsUpTo500Characters() throws Exception {
        jakarta.persistence.Column col = Order.class.getDeclaredField("address")
                .getAnnotation(jakarta.persistence.Column.class);
        assertNotNull(col);
        assertEquals(500, col.length());
    }

    @Test
    void adminCannotDisableSelf() {
        UserRepository repo = mock(UserRepository.class);
        User admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@triplet.local");
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        when(repo.findById(1L)).thenReturn(Optional.of(admin));

        UserService svc = new UserService(repo, new SecurityConfig().passwordEncoder());
        assertThrows(IllegalStateException.class,
                () -> svc.toggleCustomerActive(1L, "admin@triplet.local"));
        assertTrue(admin.isActive());
    }
}
