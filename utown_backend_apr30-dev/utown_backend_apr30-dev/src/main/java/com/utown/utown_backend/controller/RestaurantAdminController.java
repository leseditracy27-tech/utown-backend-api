package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.request.RestaurantRequest;
import com.utown.utown_backend.dto.response.OrderResponse;
import com.utown.utown_backend.dto.response.RestaurantResponse;
import com.utown.utown_backend.model.Order;
import com.utown.utown_backend.model.OrderStatus;
import com.utown.utown_backend.model.RestaurantStatus;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.service.OrderService;
import com.utown.utown_backend.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurant-admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Restaurant Admin", description = "Restaurant management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('RESTAURANT_OWNER')")
public class RestaurantAdminController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;

    @PostMapping("/restaurants")
    @Operation(summary = "Create restaurant")
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @RequestBody RestaurantRequest request,
            @AuthenticationPrincipal User currentUser) {
        log.info("Restaurant Admin {}: Creating restaurant", currentUser.getEmail());
        return ResponseEntity.ok(
                restaurantService.createRestaurant(currentUser.getId(), request)
        );
    }

    @PutMapping("/restaurants/{id}")
    @Operation(summary = "Update restaurant")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id,
            @RequestBody RestaurantRequest request,
            @AuthenticationPrincipal User currentUser) {
        log.info("Restaurant Admin {}: Updating restaurant {}", currentUser.getEmail(), id);
        return ResponseEntity.ok(
                restaurantService.updateRestaurant(id, request, currentUser.getId())
        );
    }

    @PatchMapping("/restaurants/{id}/status")
    @Operation(summary = "Toggle restaurant open/closed")
    public ResponseEntity<RestaurantResponse> toggleRestaurantStatus(
            @PathVariable Long id,
            @RequestParam Boolean isOpen,
            @AuthenticationPrincipal User currentUser) {

        RestaurantStatus status =
                isOpen ? RestaurantStatus.OPEN : RestaurantStatus.CLOSED;

        log.info(
                "Restaurant Admin {}: Setting restaurant {} status to {}",
                currentUser.getEmail(),
                id,
                status
        );

        return ResponseEntity.ok(
                restaurantService.updateRestaurantStatus(
                        id,
                        status,
                        currentUser.getId()
                )
        );
    }

    @GetMapping("/orders")
    @Operation(summary = "Get orders for my restaurant")
    public ResponseEntity<Page<OrderResponse>> getMyRestaurantOrders(
            @AuthenticationPrincipal User currentUser,
            Pageable pageable,
            @RequestParam(required = false) OrderStatus status) {

        log.info("Restaurant Admin {}: Fetching orders", currentUser.getEmail());

        Long restaurantId =
                restaurantService.getRestaurantByOwnerId(currentUser.getId())
                        .getId();

        return ResponseEntity.ok(
                orderService.getOrdersByRestaurant(
                        restaurantId,
                        pageable,
                        status
                )
        );
    }

    @PatchMapping("/orders/{orderId}/status")
    @Operation(summary = "Update order status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status,
            @AuthenticationPrincipal User currentUser) {

        log.info(
                "Restaurant Admin {}: Updating order {} status to {}",
                currentUser.getEmail(),
                orderId,
                status
        );

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, status)
        );
    }
}