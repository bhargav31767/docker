package com.example.artgallery.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ArtItemDTO {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String category;
    private String imageUrl;
    private Long sellerId;
    private String sellerName;

    // This field was added
    private List<ReviewDTO> reviews;
}