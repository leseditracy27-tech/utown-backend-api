package com.utown.utown_backend.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class RestaurantRequest {
    private String name;
    private String description;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String phone;
    private String email;
    private String cuisineType;
    private BigDecimal minOrderAmount;
    private BigDecimal deliveryFee;
    private MultipartFile logo;
}