package com.utown.utown_backend.service;

import com.utown.utown_backend.model.Restaurant;
import com.utown.utown_backend.model.Role;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.repository.RestaurantRepository;
import com.utown.utown_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;

    public List<User> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }

    @Transactional
    public User updateUserRole(Long userId, String role) {
        log.debug("Updating user {} role to {}", userId, role);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(Role.valueOf(role));
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        log.debug("Deleting user {}", userId);
        userRepository.deleteById(userId);
    }

    public List<Restaurant> getAllRestaurants() {
        log.debug("Fetching all restaurants");
        return restaurantRepository.findAll();
    }
}