package com.utown.utown_backend.dto.response;

import com.utown.utown_backend.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long id;

    private OrderStatus status;

    private Long restaurantId;

    private String restaurantName;

    private BigDecimal totalAmount;

    private String deliveryAddress;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<OrderItemResponse> items;
}