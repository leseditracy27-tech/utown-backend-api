package com.utown.utown_backend.dto.request;

import lombok.Data;

@Data
public class CartItemRequest {
    private Long menuItemId;
    private Integer quantity;
}
