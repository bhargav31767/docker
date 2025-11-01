package com.example.artgallery.repository;

import com.example.artgallery.dto.OrderDTO;
import com.example.artgallery.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT new com.example.artgallery.dto.OrderDTO$OrderItemDTO(oi.artItem.id, oi.artItem.title, oi.quantity, oi.priceAtPurchase, oi.artItem.imageUrl, oi.artItem.seller.name) FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<OrderDTO.OrderItemDTO> findItemsByOrderId(@Param("orderId") Long orderId);

}