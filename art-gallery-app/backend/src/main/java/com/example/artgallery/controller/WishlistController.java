package com.example.artgallery.controller;

import com.example.artgallery.model.ArtItem;
import com.example.artgallery.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import com.example.artgallery.dto.ArtItemDTO;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    private String getCurrentUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping
    public ResponseEntity<Set<Long>> getWishlist() {
        Set<ArtItem> wishlistItems = wishlistService.getWishlist(getCurrentUserEmail());
        Set<Long> artItemIds = wishlistItems.stream().map(ArtItem::getId).collect(Collectors.toSet());
        return ResponseEntity.ok(artItemIds);
    }

    @PostMapping("/{artItemId}")
    public ResponseEntity<Void> addToWishlist(@PathVariable Long artItemId) {
        wishlistService.addToWishlist(artItemId, getCurrentUserEmail());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{artItemId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long artItemId) {
        wishlistService.removeFromWishlist(artItemId, getCurrentUserEmail());
        return ResponseEntity.ok().build();
    }
}