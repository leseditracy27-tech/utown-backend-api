package com.utown.utown_backend.exception;

public class MenuItemUnavailableException extends RuntimeException {

    private final Long menuItemId;

    public MenuItemUnavailableException(Long menuItemId) {
        super("Menu item is unavailable: " + menuItemId);
        this.menuItemId = menuItemId;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }
}