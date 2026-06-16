package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.request.RestaurantRequest;
import com.utown.utown_backend.dto.request.RestaurantStatusUpdateRequest;
import com.utown.utown_backend.dto.response.RestaurantResponse;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.repository.UserRepository;
import com.utown.utown_backend.service.RestaurantService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Restaurants", description = "Endpoints for managing restaurants and restaurant owners")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final UserRepository userRepository;

    // =========================
    // GET ALL RESTAURANTS
    // =========================
    @GetMapping
    public ResponseEntity<Page<RestaurantResponse>> getAllRestaurants(

            @Parameter(description = "Pagination information")
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                restaurantService.getAllRestaurants(pageable)
        );
    }

    // =========================
    // CREATE RESTAURANT
    // =========================
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<RestaurantResponse> createRestaurant(

            @Valid @RequestBody RestaurantRequest request,

            @AuthenticationPrincipal
            org.springframework.security.core.userdetails.User principal
    ) {

        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        RestaurantResponse created =
                restaurantService.createRestaurant(user.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // =========================
    // GET RESTAURANT BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                restaurantService.getRestaurantById(id)
        );
    }

    // =========================
    // UPDATE RESTAURANT STATUS
    // =========================
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponse> updateRestaurantStatus(

            @PathVariable Long id,
            @Valid @RequestBody RestaurantStatusUpdateRequest request,

            @AuthenticationPrincipal
            org.springframework.security.core.userdetails.User principal
    ) {

        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                restaurantService.updateRestaurantStatus(
                        id,
                        request.getStatus(),
                        user.getId()
                )
        );
    }

    // =========================
    // UPDATE RESTAURANT
    // =========================
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER') or hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponse> updateRestaurant(

            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request,

            @AuthenticationPrincipal
            org.springframework.security.core.userdetails.User principal
    ) {

        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                restaurantService.updateRestaurant(
                        id,
                        request,
                        user.getId()
                )
        );
    }

    // =========================
    // DELETE RESTAURANT
    // =========================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {

        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // MY RESTAURANTS
    // =========================
    @GetMapping("/my-restaurants")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<Page<RestaurantResponse>> getMyRestaurants(

            @AuthenticationPrincipal
            org.springframework.security.core.userdetails.User principal,

            Pageable pageable
    ) {

        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
                restaurantService.getRestaurantsByOwner(user.getId(), pageable)
        );
    }
}