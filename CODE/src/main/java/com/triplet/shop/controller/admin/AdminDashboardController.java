package com.triplet.shop.controller.admin;

import com.triplet.shop.entity.OrderStatus;
import com.triplet.shop.entity.Role;
import com.triplet.shop.repository.CategoryRepository;
import com.triplet.shop.repository.OrderRepository;
import com.triplet.shop.repository.ProductRepository;
import com.triplet.shop.repository.UserRepository;
import com.triplet.shop.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminDashboardController(OrderRepository orderRepository,
                                    OrderService orderService,
                                    UserRepository userRepository,
                                    ProductRepository productRepository,
                                    CategoryRepository categoryRepository) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("pendingOrders", orderRepository.countByStatus(OrderStatus.PENDING));
        model.addAttribute("totalSales", orderService.sumActiveSales());
        model.addAttribute("totalCustomers", userRepository.countByRole(Role.CUSTOMER));
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        return "admin/dashboard";
    }
}
