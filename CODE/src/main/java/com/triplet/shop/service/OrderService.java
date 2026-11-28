package com.triplet.shop.service;

import com.triplet.shop.dto.CartItemView;
import com.triplet.shop.entity.*;
import com.triplet.shop.repository.OrderRepository;
import com.triplet.shop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final DateTimeFormatter REF_DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final String REF_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PricingService pricingService;
    private final BigDecimal deliveryFee;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        PricingService pricingService,
                        @Value("${app.delivery-fee:30000}") BigDecimal deliveryFee) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.pricingService = pricingService;
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public List<CartItemView> buildCartView(CartService cart, boolean isMember) {
        Map<CartService.CartKey, Integer> entries = cart.getItems();
        if (entries.isEmpty()) return List.of();

        Set<Long> ids = entries.keySet().stream()
                .map(CartService.CartKey::productId)
                .collect(Collectors.toSet());
        Map<Long, Product> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        List<CartItemView> result = new ArrayList<>();
        for (Map.Entry<CartService.CartKey, Integer> entry : entries.entrySet()) {
            Product p = byId.get(entry.getKey().productId());
            if (p == null || p.getStatus() != ProductStatus.ACTIVE) continue;
            int qty = entry.getValue();
            BigDecimal unit = pricingService.unitPrice(p, isMember);
            BigDecimal line = pricingService.lineTotal(p, qty, isMember);
            result.add(new CartItemView(
                    p.getId(), p.getName(), p.getSlug(), p.getImagePath(),
                    entry.getKey().size(), qty, p.getStock(), unit, line
            ));
        }
        return result;
    }

    @Transactional
    public Order placeOrder(User user, String customerName, String email,
                            String phone, String address, CartService cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống.");
        }
        String name = trim(customerName);
        String mail = trim(email);
        String tel = trim(phone);
        String addr = trim(address);
        if (name.isEmpty() || mail.isEmpty() || tel.isEmpty() || addr.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ họ tên, email, số điện thoại và địa chỉ.");
        }

        boolean isMember = user != null;
        Map<CartService.CartKey, Integer> cartItems = cart.getItems();

        // Aggregate total quantity per product across sizes and lock in ascending ID order
        Map<Long, Integer> qtyByProduct = new TreeMap<>();
        for (Map.Entry<CartService.CartKey, Integer> e : cartItems.entrySet()) {
            qtyByProduct.merge(e.getKey().productId(), e.getValue(), Integer::sum);
        }

        Map<Long, Product> lockedProducts = new HashMap<>();
        for (Map.Entry<Long, Integer> req : qtyByProduct.entrySet()) {
            Product p = productRepository.findByIdForUpdate(req.getKey())
                    .orElseThrow(() -> new IllegalStateException("Sản phẩm không tồn tại."));
            if (p.getStatus() != ProductStatus.ACTIVE) {
                throw new IllegalStateException("Sản phẩm '" + p.getName() + "' hiện không còn bán.");
            }
            if (p.getStock() < req.getValue()) {
                throw new IllegalStateException("Sản phẩm '" + p.getName() + "' chỉ còn " + p.getStock() + " sản phẩm.");
            }
            p.setStock(p.getStock() - req.getValue());
            productRepository.save(p);
            lockedProducts.put(p.getId(), p);
        }

        Order order = new Order();
        order.setReference(generateUniqueReference());
        order.setUser(user);
        order.setCustomerName(name);
        order.setEmail(mail);
        order.setPhone(tel);
        order.setAddress(addr);
        order.setPaymentMethod("SIMULATED");
        order.setStatus(OrderStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<CartService.CartKey, Integer> entry : cartItems.entrySet()) {
            Product p = lockedProducts.get(entry.getKey().productId());
            int qty = entry.getValue();
            BigDecimal unitPrice = pricingService.unitPrice(p, isMember);
            BigDecimal lineTotal = pricingService.lineTotal(p, qty, isMember);

            OrderItem item = new OrderItem();
            item.setProduct(p);
            item.setProductName(p.getName());
            item.setSelectedSize(entry.getKey().size());
            item.setUnitPrice(unitPrice);
            item.setQuantity(qty);
            item.setLineTotal(lineTotal);
            order.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        order.setSubtotal(subtotal);
        order.setDiscount(BigDecimal.ZERO);
        order.setDeliveryFee(deliveryFee);
        order.setTotal(subtotal.add(deliveryFee));

        Order saved = orderRepository.save(order);
        cart.clear();
        return saved;
    }

    public Optional<Order> findByReference(String reference) {
        return orderRepository.findByReference(reference);
    }

    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findWithItemsById(id);
    }

    public BigDecimal sumActiveSales() {
        BigDecimal sum = orderRepository.sumCompletedOrActiveSales();
        return sum == null ? BigDecimal.ZERO : sum;
    }

    private String generateUniqueReference() {
        String datePart = LocalDate.now().format(REF_DATE);
        for (int i = 0; i < 10; i++) {
            StringBuilder suffix = new StringBuilder(4);
            for (int j = 0; j < 4; j++) {
                suffix.append(REF_CHARS.charAt(RANDOM.nextInt(REF_CHARS.length())));
            }
            String ref = "TT-" + datePart + "-" + suffix;
            if (orderRepository.findByReference(ref).isEmpty()) {
                return ref;
            }
        }
        return "TT-" + datePart + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
