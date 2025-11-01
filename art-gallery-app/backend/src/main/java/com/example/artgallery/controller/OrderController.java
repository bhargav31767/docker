package com.example.artgallery.controller;

import com.example.artgallery.dto.BuyNowRequestDTO;
import com.example.artgallery.dto.MessageResponse;
import com.example.artgallery.dto.OrderDTO;
import com.example.artgallery.model.OrderStatus;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.UserRepository;
import com.example.artgallery.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderDTO.CartItem[] cartItems) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        orderService.createOrder(cartItems, userEmail);
        return ResponseEntity.ok(new MessageResponse("Order placed successfully."));
    }
    
    @PostMapping("/buy-now")
    public ResponseEntity<?> buyNow(@RequestBody BuyNowRequestDTO request) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        orderService.createSingleItemOrder(request, userEmail);
        return ResponseEntity.ok(new MessageResponse("Order placed successfully."));
    }

    @GetMapping("/my-history")
    public ResponseEntity<List<OrderDTO>> getMyOrderHistory() {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User buyer = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        List<OrderDTO> orders = orderService.getOrdersForBuyer(buyer.getId());
        return ResponseEntity.ok(orders);
    }
    
    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @RequestBody Map<String, String> statusUpdate) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        OrderStatus status = OrderStatus.valueOf(statusUpdate.get("status").toUpperCase());
        orderService.updateOrderStatus(orderId, status, user);
        return ResponseEntity.ok(new MessageResponse("Order status updated successfully."));
    }

    @DeleteMapping("/my-history")
    public ResponseEntity<?> clearMyOrderHistory() {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        orderService.deleteOrderHistoryForUser(userEmail);
        return ResponseEntity.ok(new MessageResponse("Order history cleared successfully."));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long orderId) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        orderService.deleteOrderById(orderId, userEmail);
        return ResponseEntity.ok(new MessageResponse("Order deleted successfully."));
    }
}