package com.triplet.shop.service;

import com.triplet.shop.entity.Role;
import com.triplet.shop.entity.User;
import com.triplet.shop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String name, String email, String phone, String address, String rawPassword) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (cleanName.isEmpty() || cleanEmail.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ họ tên và email.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email này đã được đăng ký.");
        }

        User user = new User();
        user.setName(cleanName);
        user.setEmail(cleanEmail);
        user.setPhone(phone == null ? null : phone.trim());
        user.setAddress(address == null ? null : address.trim());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.CUSTOMER);
        user.setActive(true);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
    }

    @Transactional
    public User updateProfile(String email, String name, String phone, String address) {
        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalized)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        user.setName(cleanName);
        user.setPhone(phone == null ? null : phone.trim());
        user.setAddress(address == null ? null : address.trim());
        return userRepository.save(user);
    }

    public List<User> findAllCustomers() {
        return userRepository.findByRoleOrderByIdDesc(Role.CUSTOMER);
    }

    @Transactional
    public User toggleCustomerActive(Long userId, String actingAdminEmail) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));
        String acting = actingAdminEmail == null ? "" : actingAdminEmail.trim().toLowerCase(Locale.ROOT);
        if (target.getEmail() != null && target.getEmail().equalsIgnoreCase(acting)) {
            throw new IllegalStateException("You cannot disable your own account.");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new IllegalStateException("Admin accounts cannot be disabled here.");
        }
        target.setActive(!target.isActive());
        return userRepository.save(target);
    }
}
