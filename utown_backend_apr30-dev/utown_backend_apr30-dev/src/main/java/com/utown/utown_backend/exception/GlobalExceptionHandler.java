package com.utown.utown_backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status, String code, String message, HttpServletRequest request) {
        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .code(code)
                .message(message)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(response);
    }

    // Existing handlers (abbreviated for brevity – keep all your original ones)

    @ExceptionHandler(RestaurantNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleRestaurantNotFound(RestaurantNotFoundException ex, HttpServletRequest request) {
        log.warn("Restaurant not found: {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, "RESTAURANT_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        log.warn("Order not found: {}", ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(RestaurantClosedException.class)
    public ResponseEntity<ApiErrorResponse> handleRestaurantClosed(RestaurantClosedException ex, HttpServletRequest request) {
        log.warn("Restaurant closed: {}", ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, "RESTAURANT_CLOSED", ex.getMessage(), request);
    }

    // NEW handlers
    @ExceptionHandler(CartEmptyException.class)
    public ResponseEntity<ApiErrorResponse> handleCartEmpty(CartEmptyException ex, HttpServletRequest request) {
        log.warn("Cart empty: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "CART_EMPTY", ex.getMessage(), request);
    }
}