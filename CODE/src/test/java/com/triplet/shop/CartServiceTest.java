package com.triplet.shop;

import com.triplet.shop.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartServiceTest {

    private CartService cart;

    @BeforeEach
    void setUp() {
        cart = new CartService();
    }

    @Test
    void addKeysItemsSeparatelyBySize() {
        cart.add(1L, "m", 2);
        cart.add(1L, "L", 1);
        cart.add(1L, "M", 1);

        assertEquals(3, cart.getQuantity(1L, "M"));
        assertEquals(1, cart.getQuantity(1L, "L"));
        assertEquals(4, cart.getTotalQuantityForProduct(1L));
        assertEquals(4, cart.count());
        assertEquals(2, cart.getItems().size());
    }

    @Test
    void blankSizeDefaultsToM() {
        cart.add(2L, "  ", 2);
        assertEquals(2, cart.getQuantity(2L, "M"));
    }

    @Test
    void addRejectsNonPositiveQty() {
        assertThrows(IllegalArgumentException.class, () -> cart.add(1L, "M", 0));
        assertThrows(IllegalArgumentException.class, () -> cart.add(1L, "M", -3));
    }

    @Test
    void updateZeroRemovesItemAndClearEmptiesCart() {
        cart.add(1L, "M", 2);
        cart.add(2L, "XL", 1);

        cart.update(1L, "M", 5);
        assertEquals(5, cart.getQuantity(1L, "M"));

        cart.update(1L, "M", 0);
        assertEquals(0, cart.getQuantity(1L, "M"));
        assertEquals(1, cart.count());

        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.count());
    }
}
