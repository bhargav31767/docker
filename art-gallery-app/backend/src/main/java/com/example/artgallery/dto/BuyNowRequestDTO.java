package com.example.artgallery.dto;

import lombok.Data;

@Data
public class BuyNowRequestDTO {
    private Long artItemId;
    private int quantity;
}