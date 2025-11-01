package com.example.artgallery.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.Instant;

@Data
public class ReviewDTO {
    private Long id;

    @Min(1)
    @Max(5)
    private int rating;
    
    @NotBlank
    private String comment;
    
    private Instant reviewDate;
    private String userName;
    private Long userId;
}