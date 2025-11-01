package com.example.artgallery.service;

import com.example.artgallery.dto.ArtItemDTO;
import com.example.artgallery.dto.ArtistDTO;
import com.example.artgallery.model.ArtItem;
import com.example.artgallery.model.Role;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.ArtItemRepository;
import com.example.artgallery.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ArtistService {

    private final UserRepository userRepository;
    private final ArtItemRepository artItemRepository;

    public ArtistService(UserRepository userRepository, ArtItemRepository artItemRepository) {
        this.userRepository = userRepository;
        this.artItemRepository = artItemRepository;
    }

    public List<ArtistDTO> getAllArtists() {
        return userRepository.findByRole(Role.ROLE_SELLER).stream()
                .map(this::convertUserToArtistDto)
                .collect(Collectors.toList());
    }

    public Optional<ArtistDTO> getArtistById(Long id) {
        return userRepository.findById(id)
                .filter(user -> user.getRole() == Role.ROLE_SELLER)
                .map(this::convertUserToArtistDtoWithArt);
    }

    private ArtistDTO convertUserToArtistDto(User user) {
        ArtistDTO dto = new ArtistDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setBio(user.getBio());
        return dto;
    }
    
    private ArtistDTO convertUserToArtistDtoWithArt(User user) {
        ArtistDTO dto = convertUserToArtistDto(user);
        List<ArtItemDTO> artItems = artItemRepository.findBySellerId(user.getId())
            .stream()
            .map(this::convertArtItemToDto)
            .collect(Collectors.toList());
        dto.setArtItems(artItems);
        return dto;
    }

    private ArtItemDTO convertArtItemToDto(ArtItem artItem) {
        ArtItemDTO dto = new ArtItemDTO();
        dto.setId(artItem.getId());
        dto.setTitle(artItem.getTitle());
        dto.setPrice(artItem.getPrice());
        dto.setImageUrl(artItem.getImageUrl());
        dto.setCategory(artItem.getCategory());
        // Add other fields if needed
        return dto;
    }
}