package com.example.artgallery.service;

import com.example.artgallery.dto.BuyNowRequestDTO;
import com.example.artgallery.dto.OrderDTO;
import com.example.artgallery.model.*;
import com.example.artgallery.repository.ArtItemRepository;
import com.example.artgallery.repository.OrderRepository;
import com.example.artgallery.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ArtItemRepository artItemRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository, ArtItemRepository artItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.artItemRepository = artItemRepository;
    }

    public Order createOrder(OrderDTO.CartItem[] cartItems, String buyerEmail) {
        User buyer = userRepository.findByEmail(buyerEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Order order = new Order();
        order.setBuyer(buyer);
        order.setOrderDate(Instant.now());
        order.setStatus(OrderStatus.PROCESSING);
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderDTO.CartItem itemDto : cartItems) {
            ArtItem artItem = artItemRepository.findById(itemDto.getArtItemId()).orElseThrow(() -> new RuntimeException("ArtItem not found"));
            if (artItem.getSeller().getId().equals(buyer.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot purchase your own art piece.");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setArtItem(artItem);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPriceAtPurchase(artItem.getPrice());
            order.getItems().add(orderItem);
            totalAmount = totalAmount.add(artItem.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
        }
        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    public Order createSingleItemOrder(BuyNowRequestDTO request, String buyerEmail) {
        User buyer = userRepository.findByEmail(buyerEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        ArtItem artItem = artItemRepository.findById(request.getArtItemId()).orElseThrow(() -> new RuntimeException("ArtItem not found"));
        if (artItem.getSeller().getId().equals(buyer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot purchase your own art piece.");
        }
        Order order = new Order();
        order.setBuyer(buyer);
        order.setOrderDate(Instant.now());
        order.setStatus(OrderStatus.PROCESSING);
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setArtItem(artItem);
        orderItem.setQuantity(request.getQuantity());
        orderItem.setPriceAtPurchase(artItem.getPrice());
        order.getItems().add(orderItem);
        BigDecimal totalAmount = artItem.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }
    
    public Order updateOrderStatus(Long orderId, OrderStatus status, User user) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        boolean isSellerOfItem = order.getItems().stream().anyMatch(item -> item.getArtItem().getSeller().getId().equals(user.getId()));
        if (!isSellerOfItem && user.getRole() != Role.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this order's status.");
        }
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersForBuyer(Long buyerId) {
        return orderRepository.findByBuyerId(buyerId).stream()
                .map(this::convertOrderToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersForSeller(Long sellerId) {
        return orderRepository.findOrdersBySellerId(sellerId).stream()
                .map(this::convertOrderToDto)
                .collect(Collectors.toList());
    }
    
    public void deleteOrderById(Long orderId, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getBuyer().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own orders.");
        }
        orderRepository.deleteById(orderId);
    }
    
    public void deleteOrderHistoryForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        orderRepository.deleteByBuyerId(user.getId());
    }

    private OrderDTO convertOrderToDto(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setBuyerName(order.getBuyer().getName());
        dto.setStatus(order.getStatus().toString());
        List<OrderDTO.OrderItemDTO> itemDtos = order.getItems().stream().map(orderItem -> {
            OrderDTO.OrderItemDTO itemDto = new OrderDTO.OrderItemDTO();
            itemDto.setArtItemId(orderItem.getArtItem().getId()); 
            itemDto.setTitle(orderItem.getArtItem().getTitle());
            itemDto.setQuantity(orderItem.getQuantity());
            itemDto.setPriceAtPurchase(orderItem.getPriceAtPurchase());
            itemDto.setImageUrl(orderItem.getArtItem().getImageUrl());
            itemDto.setSellerName(orderItem.getArtItem().getSeller().getName());
            return itemDto;
        }).collect(Collectors.toList());
        dto.setOrderItems(itemDtos);
        return dto;
    }
}