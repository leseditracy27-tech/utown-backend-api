package com.utown.utown_backend.dto.response;

import com.utown.utown_backend.model.RestaurantStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class RestaurantResponse {
    private Long id;
    private String name;
    private String description;
    private String logoUrl;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String cuisineType;
    private BigDecimal deliveryFee;

    // Replace old Boolean isOpen with enum status
    private RestaurantStatus status;

    private Double ratingAvg;
}