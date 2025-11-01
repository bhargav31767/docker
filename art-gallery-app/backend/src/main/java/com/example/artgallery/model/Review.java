package com.example.artgallery.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating;

    @Lob
    private String comment;

    private Instant reviewDate = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "art_item_id")
    @JsonIgnore
    private ArtItem artItem;

    @ManyToOne(fetch = FetchType.EAGER) // Eager fetch user to get name easily
    @JoinColumn(name = "user_id")
    private User user;
}