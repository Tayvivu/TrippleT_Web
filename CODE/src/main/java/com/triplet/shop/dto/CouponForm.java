package com.triplet.shop.dto;

import com.triplet.shop.entity.Coupon;
import com.triplet.shop.entity.CouponType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
public class CouponForm {

    private Long id;

    @NotBlank(message = "Coupon code is required.")
    @Size(max = 50, message = "Coupon code must be at most 50 characters.")
    private String code;

    @NotNull(message = "Discount type is required.")
    private CouponType type = CouponType.PERCENT;

    @NotNull(message = "Discount value is required.")
    @DecimalMin(value = "0", message = "Discount value must be 0 or greater.")
    private BigDecimal value;

    private boolean active = true;

    public static CouponForm fromEntity(Coupon c) {
        CouponForm form = new CouponForm();
        form.setId(c.getId());
        form.setCode(c.getCode());
        form.setType(c.getType());
        form.setValue(c.getValue());
        form.setActive(c.isActive());
        return form;
    }
}
