package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.request.CheckoutRequest;
import com.utown.utown_backend.dto.response.OrderResponse;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.repository.UserRepository;
import com.utown.utown_backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer", description = "Customer endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @PostMapping("/orders")
    @Operation(summary = "Create order")
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody CheckoutRequest request,
            @AuthenticationPrincipal User currentUser) {

        log.info(
                "Customer {} creating order for restaurant {}",
                currentUser.getEmail(),
                request.getRestaurantId()
        );

        OrderResponse response = orderService.checkout(
                request);


        return ResponseEntity.ok(response);
    }
}