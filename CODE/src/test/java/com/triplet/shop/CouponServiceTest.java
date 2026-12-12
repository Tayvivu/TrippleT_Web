package com.triplet.shop;

import com.triplet.shop.dto.CouponForm;
import com.triplet.shop.entity.Coupon;
import com.triplet.shop.entity.CouponType;
import com.triplet.shop.repository.CouponRepository;
import com.triplet.shop.service.CouponService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock private CouponRepository couponRepository;
    private CouponService couponService;

    @BeforeEach
    void setUp() {
        couponService = new CouponService(couponRepository);
    }

    @Test
    void percentDiscountCalculatesAndNormalizesCode() {
        Coupon c = new Coupon();
        c.setCode("SAVE15");
        c.setType(CouponType.PERCENT);
        c.setValue(new BigDecimal("15"));
        c.setActive(true);
        when(couponRepository.findByCodeIgnoreCase("SAVE15")).thenReturn(Optional.of(c));

        CouponService.AppliedCoupon applied = couponService.apply("  save15 ", new BigDecimal("200000"));
        assertEquals("SAVE15", applied.code());
        assertEquals(new BigDecimal("30000"), applied.discount());
    }

    @Test
    void fixedDiscountCappedAtSubtotal() {
        Coupon c = new Coupon();
        c.setCode("FLAT100K");
        c.setType(CouponType.FIXED);
        c.setValue(new BigDecimal("100000"));
        c.setActive(true);
        when(couponRepository.findByCodeIgnoreCase("FLAT100K")).thenReturn(Optional.of(c));

        CouponService.AppliedCoupon applied = couponService.apply("FLAT100K", new BigDecimal("60000"));
        assertEquals(new BigDecimal("60000"), applied.discount());
    }

    @Test
    void inactiveCouponIsRejected() {
        Coupon c = new Coupon();
        c.setCode("OLD10");
        c.setType(CouponType.PERCENT);
        c.setValue(new BigDecimal("10"));
        c.setActive(false);
        when(couponRepository.findByCodeIgnoreCase("OLD10")).thenReturn(Optional.of(c));

        assertThrows(IllegalArgumentException.class,
                () -> couponService.apply("OLD10", new BigDecimal("100000")));
    }

    @Test
    void saveRejectsPercentOver100AndNegativeFixed() {
        CouponForm over100 = new CouponForm();
        over100.setCode("BADPCT");
        over100.setType(CouponType.PERCENT);
        over100.setValue(new BigDecimal("101"));
        assertThrows(IllegalArgumentException.class, () -> couponService.save(over100));

        CouponForm negFixed = new CouponForm();
        negFixed.setCode("BADFIX");
        negFixed.setType(CouponType.FIXED);
        negFixed.setValue(new BigDecimal("-1000"));
        assertThrows(IllegalArgumentException.class, () -> couponService.save(negFixed));
    }

    @Test
    void saveValidCouponUppercasesCode() {
        CouponForm form = new CouponForm();
        form.setCode("  student20k ");
        form.setType(CouponType.FIXED);
        form.setValue(new BigDecimal("20000"));
        form.setActive(true);

        when(couponRepository.findByCodeIgnoreCase("STUDENT20K")).thenReturn(Optional.empty());
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        Coupon saved = couponService.save(form);
        assertEquals("STUDENT20K", saved.getCode());
        assertEquals(new BigDecimal("20000"), saved.getValue());
        assertTrue(saved.isActive());
    }
}
