package com.triplet.shop.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Session cart (works for guests & members). Keyed by (productId, size). */
@Component
@SessionScope
public class CartService implements Serializable {

    private static final long serialVersionUID = 1L;

    public record CartKey(Long productId, String size) implements Serializable {
        private static final long serialVersionUID = 1L;
    }

    private final Map<CartKey, Integer> items = new LinkedHashMap<>();

    public void add(Long productId, String size, int qty) {
        if (productId == null) {
            throw new IllegalArgumentException("Thiếu mã sản phẩm.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        }
        items.merge(new CartKey(productId, normalizeSize(size)), qty, Integer::sum);
    }

    public void update(Long productId, String size, int qty) {
        CartKey key = new CartKey(productId, normalizeSize(size));
        if (qty <= 0) {
            items.remove(key);
        } else {
            items.put(key, qty);
        }
    }

    public void remove(Long productId, String size) {
        items.remove(new CartKey(productId, normalizeSize(size)));
    }

    public void clear() {
        items.clear();
    }

    public Map<CartKey, Integer> getItems() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(items));
    }

    public int count() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getQuantity(Long productId, String size) {
        return items.getOrDefault(new CartKey(productId, normalizeSize(size)), 0);
    }

    public int getTotalQuantityForProduct(Long productId) {
        return items.entrySet().stream()
                .filter(e -> e.getKey().productId().equals(productId))
                .mapToInt(Map.Entry::getValue)
                .sum();
    }

    public static String normalizeSize(String size) {
        if (size == null || size.isBlank()) {
            return "M";
        }
        String clean = size.trim().toUpperCase();
        return clean.length() > 10 ? clean.substring(0, 10) : clean;
    }
}
