package com.example.artgallery.service;

import com.example.artgallery.dto.ReviewDTO;
import com.example.artgallery.model.ArtItem;
import com.example.artgallery.model.Review;
import com.example.artgallery.model.User;
import com.example.artgallery.repository.ArtItemRepository;
import com.example.artgallery.repository.OrderRepository;
import com.example.artgallery.repository.ReviewRepository;
import com.example.artgallery.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ArtItemRepository artItemRepository;
    private final OrderRepository orderRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository, ArtItemRepository artItemRepository, OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.artItemRepository = artItemRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public ReviewDTO addReview(Long artItemId, ReviewDTO reviewDTO, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Verify the user has purchased this item before allowing a review
        boolean hasPurchased = orderRepository.existsByBuyerIdAndItems_ArtItemId(user.getId(), artItemId);
        if (!hasPurchased) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only review items you have purchased.");
        }

        ArtItem artItem = artItemRepository.findById(artItemId)
                .orElseThrow(() -> new RuntimeException("Art item not found"));

        Review review = new Review();
        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());
        review.setUser(user);
        review.setArtItem(artItem);

        Review savedReview = reviewRepository.save(review);
        return convertToDto(savedReview);
    }

    private ReviewDTO convertToDto(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setReviewDate(review.getReviewDate());
        dto.setUserName(review.getUser().getName());
        dto.setUserId(review.getUser().getId());
        return dto;
    }
}