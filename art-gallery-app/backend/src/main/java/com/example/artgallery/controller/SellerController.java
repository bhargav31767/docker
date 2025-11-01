package com.example.artgallery.controller;

import com.example.artgallery.dto.ArtItemDTO;
import com.example.artgallery.model.ArtItem;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.ArtItemRepository;
import com.example.artgallery.repository.UserRepository;
import com.example.artgallery.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    @Autowired
    private ArtItemRepository artItemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping(value = "/art", consumes = {"multipart/form-data"})
    public ResponseEntity<?> createArtItem(@RequestParam("title") String title,
                                           @RequestParam("description") String description,
                                           @RequestParam("price") BigDecimal price,
                                           @RequestParam("category") String category,
                                           @RequestParam("image") MultipartFile image) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Seller not found"));

        String filename = fileStorageService.save(image);
        String imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(filename)
                .toUriString();

        ArtItem artItem = new ArtItem();
        artItem.setTitle(title);
        artItem.setDescription(description);
        artItem.setPrice(price);
        artItem.setCategory(category);
        artItem.setSeller(seller);
        artItem.setImageUrl(imageUrl.replace("http://localhost:8081", ""));

        ArtItem savedItem = artItemRepository.save(artItem);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(savedItem.getId()).toUri();

        ArtItemDTO dto = convertToDto(savedItem);
        return ResponseEntity.created(location).body(dto);
    }

    @GetMapping("/art")
    public List<ArtItemDTO> getMyArtItems() {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Seller not found"));
        
        return artItemRepository.findBySellerId(seller.getId()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/art/{id}")
    public ResponseEntity<?> deleteArtItem(@PathVariable Long id) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Seller not found"));

        return artItemRepository.findById(id).map(artItem -> {
            if (!artItem.getSeller().getId().equals(seller.getId())) {
                return ResponseEntity.status(403).body("You can only delete your own art items.");
            }
            artItemRepository.delete(artItem);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    private ArtItemDTO convertToDto(ArtItem artItem) {
        ArtItemDTO dto = new ArtItemDTO();
        dto.setId(artItem.getId());
        dto.setTitle(artItem.getTitle());
        dto.setDescription(artItem.getDescription());
        dto.setPrice(artItem.getPrice());
        dto.setCategory(artItem.getCategory());
        dto.setImageUrl(artItem.getImageUrl());
        if (artItem.getSeller() != null) {
            dto.setSellerId(artItem.getSeller().getId());
            dto.setSellerName(artItem.getSeller().getName());
        }
        return dto;
    }
}