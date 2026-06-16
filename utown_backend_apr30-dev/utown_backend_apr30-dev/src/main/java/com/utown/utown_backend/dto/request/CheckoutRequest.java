package com.utown.utown_backend.dto.request;

import lombok.Data;

@Data
public class CheckoutRequest {
    private Long restaurantId;
    private String deliveryAddress;
    private String specialInstructions;
}