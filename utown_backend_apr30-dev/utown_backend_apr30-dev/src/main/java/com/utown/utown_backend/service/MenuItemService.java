package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.request.MenuItemRequest;
import com.utown.utown_backend.model.MenuItem;
import com.utown.utown_backend.model.Restaurant;
import com.utown.utown_backend.repository.MenuItemRepository;
import com.utown.utown_backend.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public List<MenuItem> getMenuByRestaurant(Long restaurantId) {
        log.info("Getting menu for restaurant: {}", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
    }

    @Transactional
    public MenuItem addMenuItem(Long restaurantId, MenuItemRequest request) {
        log.info("Adding menu item to restaurant: {}", restaurantId);

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        MenuItem menuItem = new MenuItem();
        menuItem.setRestaurant(restaurant);
        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setImageUrl(request.getImageUrl());
        menuItem.setIsAvailable(true);

        return menuItemRepository.save(menuItem);
    }

    @Transactional
    public MenuItem updateMenuItem(Long restaurantId, Long menuItemId, MenuItemRequest request) {
        log.info("Updating menu item: {} for restaurant: {}", menuItemId, restaurantId);

        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        if (!menuItem.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("Menu item does not belong to this restaurant");
        }

        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setImageUrl(request.getImageUrl());

        return menuItemRepository.save(menuItem);
    }

    @Transactional
    public void deleteMenuItem(Long restaurantId, Long menuItemId) {
        log.info("Deleting menu item: {} from restaurant: {}", menuItemId, restaurantId);

        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        if (!menuItem.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("Menu item does not belong to this restaurant");
        }

        menuItemRepository.deleteById(menuItemId);
    }
}