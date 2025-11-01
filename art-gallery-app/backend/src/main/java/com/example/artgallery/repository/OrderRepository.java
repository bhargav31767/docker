package com.example.artgallery.repository;

import com.example.artgallery.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.buyer.id = :buyerId")
    List<Order> findByBuyerId(@Param("buyerId") Long buyerId);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.items oi WHERE oi.artItem.seller.id = :sellerId")
    List<Order> findOrdersBySellerId(@Param("sellerId") Long sellerId);

    boolean existsByBuyerIdAndItems_ArtItemId(Long buyerId, Long artItemId);

    @Modifying
    void deleteByBuyerId(Long buyerId);
}