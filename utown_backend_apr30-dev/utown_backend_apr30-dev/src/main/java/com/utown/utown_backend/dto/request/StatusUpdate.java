package com.utown.utown_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdate {

    @NotNull(message = "isOpen is required")
    private Boolean isOpen;
}