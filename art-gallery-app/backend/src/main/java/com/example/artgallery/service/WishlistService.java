package com.example.artgallery.service;

import com.example.artgallery.model.ArtItem;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.ArtItemRepository;
import com.example.artgallery.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class WishlistService {

    private final UserRepository userRepository;
    private final ArtItemRepository artItemRepository;

    public WishlistService(UserRepository userRepository, ArtItemRepository artItemRepository) {
        this.userRepository = userRepository;
        this.artItemRepository = artItemRepository;
    }

    @Transactional
    public void addToWishlist(Long artItemId, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        ArtItem artItem = artItemRepository.findById(artItemId).orElseThrow(() -> new RuntimeException("Art item not found"));
        user.getWishlist().add(artItem);
        userRepository.save(user);
    }

    @Transactional
    public void removeFromWishlist(Long artItemId, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        ArtItem artItem = artItemRepository.findById(artItemId).orElseThrow(() -> new RuntimeException("Art item not found"));
        user.getWishlist().remove(artItem);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Set<ArtItem> getWishlist(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return user.getWishlist();
    }
}