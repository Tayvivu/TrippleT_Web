package com.triplet.shop.service;

import com.triplet.shop.dto.CouponForm;
import com.triplet.shop.entity.Coupon;
import com.triplet.shop.entity.CouponType;
import com.triplet.shop.repository.CouponRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CouponService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public record AppliedCoupon(String code, BigDecimal discount) {}

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public List<Coupon> findAll() {
        return couponRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Optional<Coupon> findById(Long id) {
        return couponRepository.findById(id);
    }

    public Optional<Coupon> findByCode(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        return couponRepository.findByCodeIgnoreCase(code.trim());
    }

    @Transactional
    public Coupon save(CouponForm form) {
        String code = form.getCode() == null ? "" : form.getCode().trim().toUpperCase(Locale.ROOT);
        if (code.isEmpty()) {
            throw new IllegalArgumentException("Coupon code is required.");
        }
        if (form.getType() == null) {
            throw new IllegalArgumentException("Coupon type is required.");
        }
        if (form.getValue() == null || form.getValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon value must be 0 or greater.");
        }
        if (form.getType() == CouponType.PERCENT && form.getValue().compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100%.");
        }

        Optional<Coupon> existing = couponRepository.findByCodeIgnoreCase(code);
        if (existing.isPresent() && !existing.get().getId().equals(form.getId())) {
            throw new IllegalArgumentException("Coupon code already exists: " + code);
        }

        Coupon target = form.getId() != null
                ? couponRepository.findById(form.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Coupon not found."))
                : new Coupon();
        target.setCode(code);
        target.setType(form.getType());
        target.setValue(form.getValue());
        target.setActive(form.isActive());
        return couponRepository.save(target);
    }

    @Transactional
    public Coupon toggleActive(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Coupon not found."));
        coupon.setActive(!coupon.isActive());
        return couponRepository.save(coupon);
    }

    @Transactional
    public void delete(Long id) {
        if (!couponRepository.existsById(id)) {
            throw new IllegalArgumentException("Coupon not found.");
        }
        couponRepository.deleteById(id);
    }

    /**
     * Validates an active coupon and calculates its discount capped at subtotal.
     * Blank codes return no discount without error.
     */
    public AppliedCoupon apply(String rawCode, BigDecimal subtotal) {
        if (rawCode == null || rawCode.isBlank()) {
            return new AppliedCoupon(null, BigDecimal.ZERO);
        }
        BigDecimal safeSubtotal = (subtotal == null || subtotal.signum() < 0) ? BigDecimal.ZERO : subtotal;
        String cleanCode = rawCode.trim().toUpperCase(Locale.ROOT);
        Coupon coupon = couponRepository.findByCodeIgnoreCase(cleanCode)
                .filter(Coupon::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Coupon code is invalid or inactive."));

        if (coupon.getValue() == null || coupon.getValue().signum() < 0) {
            throw new IllegalArgumentException("Coupon configuration is invalid.");
        }

        BigDecimal discount;
        if (coupon.getType() == CouponType.PERCENT) {
            if (coupon.getValue().compareTo(HUNDRED) > 0) {
                throw new IllegalArgumentException("Percentage coupon exceeds 100%.");
            }
            discount = safeSubtotal.multiply(coupon.getValue())
                    .divide(HUNDRED, 0, RoundingMode.HALF_UP);
        } else {
            discount = coupon.getValue();
        }

        if (discount.compareTo(safeSubtotal) > 0) {
            discount = safeSubtotal;
        }
        if (discount.signum() < 0) {
            discount = BigDecimal.ZERO;
        }
        return new AppliedCoupon(coupon.getCode().toUpperCase(Locale.ROOT), discount);
    }
}
