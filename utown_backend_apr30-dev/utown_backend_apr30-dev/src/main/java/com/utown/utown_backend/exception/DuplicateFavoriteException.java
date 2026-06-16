package com.utown.utown_backend.exception;

public class DuplicateFavoriteException extends RuntimeException {

    public DuplicateFavoriteException(Long userId, Long restaurantId) {
        super("Restaurant already exists in favorites. userId="
                + userId + ", restaurantId=" + restaurantId);
    }
}