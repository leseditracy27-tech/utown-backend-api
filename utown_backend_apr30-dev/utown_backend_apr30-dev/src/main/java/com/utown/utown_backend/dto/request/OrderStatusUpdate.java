package com.utown.utown_backend.dto.request;

import com.utown.utown_backend.model.OrderStatus;
import lombok.Data;

@Data
public class OrderStatusUpdate {
    private OrderStatus status;
}