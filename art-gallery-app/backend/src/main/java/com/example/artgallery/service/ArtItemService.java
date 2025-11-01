package com.example.artgallery.service;

import com.example.artgallery.dto.ArtItemDTO;
import com.example.artgallery.dto.ReviewDTO;
import com.example.artgallery.model.ArtItem;
import com.example.artgallery.repository.ArtItemRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ArtItemService {
    private final ArtItemRepository artItemRepository;

    public ArtItemService(ArtItemRepository artItemRepository) {
        this.artItemRepository = artItemRepository;
    }

    public List<ArtItemDTO> getAllArtItems(String filterCategory, Long filterArtistId, String sortBy) {
        List<ArtItem> artItems = artItemRepository.findAll();

        Stream<ArtItem> artStream = artItems.stream();

        // Apply filters
        if (filterCategory != null && !filterCategory.isEmpty()) {
            artStream = artStream.filter(art -> art.getCategory().equalsIgnoreCase(filterCategory));
        }
        if (filterArtistId != null) {
            artStream = artStream.filter(art -> art.getSeller().getId().equals(filterArtistId));
        }
        
        List<ArtItem> filteredItems = artStream.collect(Collectors.toList());

        // Apply sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            switch (sortBy) {
                case "price_asc":
                    filteredItems.sort(Comparator.comparing(ArtItem::getPrice));
                    break;
                case "price_desc":
                    filteredItems.sort(Comparator.comparing(ArtItem::getPrice).reversed());
                    break;
                case "newest":
                default:
                    filteredItems.sort(Comparator.comparing(ArtItem::getCreatedAt).reversed());
                    break;
            }
        }

        return filteredItems.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ArtItemDTO getArtItemById(Long id) {
        return artItemRepository.findById(id)
                .map(this::convertToDtoWithReviews)
                .orElse(null);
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

    private ArtItemDTO convertToDtoWithReviews(ArtItem artItem) {
        ArtItemDTO dto = convertToDto(artItem);
        if (artItem.getReviews() != null) {
            dto.setReviews(artItem.getReviews().stream().map(review -> {
                ReviewDTO reviewDto = new ReviewDTO();
                reviewDto.setId(review.getId());
                reviewDto.setRating(review.getRating());
                reviewDto.setComment(review.getComment());
                reviewDto.setReviewDate(review.getReviewDate());
                reviewDto.setUserName(review.getUser().getName());
                reviewDto.setUserId(review.getUser().getId());
                return reviewDto;
            }).collect(Collectors.toList()));
        }
        return dto;
    }
}