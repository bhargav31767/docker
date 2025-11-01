package com.example.artgallery.controller;

import com.example.artgallery.dto.ReviewDTO;
import com.example.artgallery.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/{artItemId}")
    public ResponseEntity<ReviewDTO> addReview(@PathVariable Long artItemId, @Valid @RequestBody ReviewDTO reviewDTO) {
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        ReviewDTO savedReview = reviewService.addReview(artItemId, reviewDTO, userEmail);
        return new ResponseEntity<>(savedReview, HttpStatus.CREATED);
    }
}