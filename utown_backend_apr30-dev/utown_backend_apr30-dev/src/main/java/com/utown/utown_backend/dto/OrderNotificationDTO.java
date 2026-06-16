package com.utown.utown_backend.dto;

import com.utown.utown_backend.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderNotificationDTO {

    private Long orderId;

    private Long restaurantId;

    private Long customerId;

    private OrderStatus status;

    private LocalDateTime createdAt;
}