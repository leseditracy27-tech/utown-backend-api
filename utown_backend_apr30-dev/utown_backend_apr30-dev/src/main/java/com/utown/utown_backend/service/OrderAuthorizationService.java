package com.utown.utown_backend.service;

import com.utown.utown_backend.model.Order;
import com.utown.utown_backend.model.Restaurant;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.repository.OrderRepository;
import com.utown.utown_backend.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderAuthorizationService {

    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;

    public boolean canViewOrder(Long orderId, User user) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        boolean isCustomer =
                user.getRole().name().equals("CUSTOMER")
                        && order.getCustomer().getUser().getId().equals(user.getId());

        boolean isOwner =
                user.getRole().name().equals("RESTAURANT_OWNER")
                        && order.getRestaurant().getOwner() != null
                        && order.getRestaurant().getOwner().getUser().getId().equals(user.getId());

        boolean isAdmin = user.getRole().name().equals("ADMIN");

        return isCustomer || isOwner || isAdmin;
    }

    public boolean canManageRestaurant(Long restaurantId, User user) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        boolean isAdmin = user.getRole().name().equals("ADMIN");

        boolean isOwner =
                user.getRole().name().equals("RESTAURANT_OWNER")
                        && restaurant.getOwner().getUser().getId().equals(user.getId());

        return isAdmin || isOwner;
    }
}