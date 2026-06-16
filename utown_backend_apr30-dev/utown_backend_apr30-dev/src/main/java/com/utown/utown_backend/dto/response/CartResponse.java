package com.utown.utown_backend.dto.response;

import com.utown.utown_backend.dto.CartItem;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CartResponse {
    private List<CartItem> items;
    private BigDecimal totalAmount;
    private Integer itemCount;
}