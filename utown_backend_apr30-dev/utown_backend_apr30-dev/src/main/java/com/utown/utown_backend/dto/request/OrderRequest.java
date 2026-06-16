package com.utown.utown_backend.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequest {
    private Long restaurantId;
    private List<OrderItemRequest> items;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String specialInstructions;
}

@Data
class OrderItemRequest {
    private Long menuItemId;
    private Integer quantity;
    private BigDecimal price;
}
