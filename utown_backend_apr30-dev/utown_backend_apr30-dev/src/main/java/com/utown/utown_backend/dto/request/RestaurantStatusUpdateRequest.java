package com.utown.utown_backend.dto.request;

import com.utown.utown_backend.model.RestaurantStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantStatusUpdateRequest {

    @NotNull(message = "Restaurant status is required")
    private RestaurantStatus status;
}