package com.example.artgallery.dto;

import lombok.Data;
import java.util.List;

@Data
public class ArtistDTO {
    private Long id;
    private String name;
    private String bio;
    // This field can be used for a future profile picture feature
    // private String profilePictureUrl; 
    
    // To show art items on the artist's detail page
    private List<ArtItemDTO> artItems;
}