package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.request.MenuItemRequest;
import com.utown.utown_backend.model.MenuItem;
import com.utown.utown_backend.service.MenuItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Menu Items",
        description = "Endpoints for managing restaurant menu items"
)
public class MenuItemController {

    private final MenuItemService menuItemService;

    @Operation(
            summary = "Get restaurant menu",
            description = "Retrieve all menu items for a specific restaurant"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping
    public ResponseEntity<List<MenuItem>> getMenu(

            @Parameter(description = "Restaurant ID")
            @PathVariable Long restaurantId
    ) {

        log.info("Getting menu for restaurant: {}", restaurantId);

        return ResponseEntity.ok(
                menuItemService.getMenuByRestaurant(restaurantId)
        );
    }

    @Operation(
            summary = "Add menu item",
            description = "Add a new menu item to a restaurant. Accessible by restaurant owners only."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid menu item request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<MenuItem> addMenuItem(

            @Parameter(description = "Restaurant ID")
            @PathVariable Long restaurantId,

            @RequestBody MenuItemRequest request
    ) {

        log.info("Adding menu item to restaurant: {}", restaurantId);

        return ResponseEntity.ok(
                menuItemService.addMenuItem(
                        restaurantId,
                        request
                )
        );
    }

    @Operation(
            summary = "Update menu item",
            description = "Update an existing menu item. Accessible by restaurant owners only."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Menu item updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid menu item request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Restaurant or menu item not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{menuItemId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<MenuItem> updateMenuItem(

            @Parameter(description = "Restaurant ID")
            @PathVariable Long restaurantId,

            @Parameter(description = "Menu item ID")
            @PathVariable Long menuItemId,

            @RequestBody MenuItemRequest request
    ) {

        log.info(
                "Updating menu item: {} for restaurant: {}",
                menuItemId,
                restaurantId
        );

        return ResponseEntity.ok(
                menuItemService.updateMenuItem(
                        restaurantId,
                        menuItemId,
                        request
                )
        );
    }

    @Operation(
            summary = "Delete menu item",
            description = "Delete a menu item from a restaurant. Accessible by restaurant owners only."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Menu item deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Restaurant or menu item not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{menuItemId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<Void> deleteMenuItem(

            @Parameter(description = "Restaurant ID")
            @PathVariable Long restaurantId,

            @Parameter(description = "Menu item ID")
            @PathVariable Long menuItemId
    ) {

        log.info(
                "Deleting menu item: {} from restaurant: {}",
                menuItemId,
                restaurantId
        );

        menuItemService.deleteMenuItem(
                restaurantId,
                menuItemId
        );

        return ResponseEntity.noContent().build();
    }
}