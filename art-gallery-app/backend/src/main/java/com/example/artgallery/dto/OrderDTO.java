package com.example.artgallery.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
public class OrderDTO {
    private Long id;
    private Instant orderDate;
    private BigDecimal totalAmount;
    private String buyerName;
    private String status;
    private List<OrderItemDTO> orderItems;

    // This constructor is for the OrderRepository query
    public OrderDTO(Long id, Instant orderDate, BigDecimal totalAmount, String buyerName, String status) {
        this.id = id;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.buyerName = buyerName;
        this.status = status;
    }
    
    @Data
    public static class CartItem {
        private Long artItemId;
        private int quantity;
    }

    @Data
    @NoArgsConstructor
    public static class OrderItemDTO {
        private Long artItemId;
        private String title;
        private int quantity;
        private BigDecimal priceAtPurchase;
        private String imageUrl;
        private String sellerName;

        // This constructor is for the OrderItemRepository query
        public OrderItemDTO(Long artItemId, String title, int quantity, BigDecimal priceAtPurchase, String imageUrl, String sellerName) {
            this.artItemId = artItemId;
            this.title = title;
            this.quantity = quantity;
            this.priceAtPurchase = priceAtPurchase;
            this.imageUrl = imageUrl;
            this.sellerName = sellerName;
        }
    }
}