package com.utown.utown_backend.controller;

import com.utown.utown_backend.dto.CartItem;
import com.utown.utown_backend.dto.request.AddToCartRequest;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.service.CartService;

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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Cart", description = "Endpoints for managing customer shopping cart operations")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(@AuthenticationPrincipal User currentUser) {

        List<CartItem> items = cartService.getCartItems(currentUser.getId());
        BigDecimal total = cartService.getTotalAmount(currentUser.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        response.put("total", total);
        response.put("itemCount", items.size());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            @AuthenticationPrincipal User currentUser) {

        log.info("Customer {} adding menu item {}", currentUser.getEmail(), request.getMenuItemId());

        cartService.addItem(currentUser.getId(), request);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/remove/{menuItemId}")
    public ResponseEntity<Void> removeFromCart(
            @PathVariable Long menuItemId,
            @AuthenticationPrincipal User currentUser) {

        log.info("Removing item from cart: {}", menuItemId);

        cartService.removeItem(currentUser.getId(), menuItemId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/update/{menuItemId}")
    public ResponseEntity<Void> updateQuantity(
            @PathVariable Long menuItemId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User currentUser) {

        log.info("Updating item quantity: {} to {}", menuItemId, quantity);

        cartService.updateQuantity(currentUser.getId(), menuItemId, quantity);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User currentUser) {

        log.info("Clearing cart");

        cartService.clearCart(currentUser.getId());

        return ResponseEntity.noContent().build();
    }
}