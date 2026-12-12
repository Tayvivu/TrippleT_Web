package com.triplet.shop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CheckoutForm {

    @NotBlank(message = "Full name is required.")
    @Size(max = 120, message = "Full name must be at most 120 characters.")
    private String customerName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email must be at most 150 characters.")
    private String email;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Phone number must start with 0 or +84 followed by 9 digits.")
    private String phone;

    @NotBlank(message = "Delivery address is required.")
    @Size(max = 500, message = "Delivery address must be at most 500 characters.")
    private String address;

    @Size(max = 50, message = "Coupon code must be at most 50 characters.")
    private String couponCode;
}
