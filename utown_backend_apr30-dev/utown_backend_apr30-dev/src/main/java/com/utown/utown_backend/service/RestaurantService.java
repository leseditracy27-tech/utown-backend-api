package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.request.RestaurantRequest;
import com.utown.utown_backend.dto.response.RestaurantResponse;
import com.utown.utown_backend.model.Restaurant;
import com.utown.utown_backend.model.RestaurantOwner;
import com.utown.utown_backend.model.RestaurantStatus;
import com.utown.utown_backend.repository.RestaurantOwnerRepository;
import com.utown.utown_backend.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantOwnerRepository ownerRepository;

    /**
     * Create a new restaurant
     */
    @Transactional
    public RestaurantResponse createRestaurant(Long userId, RestaurantRequest request) {
        log.info("Creating restaurant for user: {}", userId);

        RestaurantOwner owner = ownerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User is not a restaurant owner"));

        Restaurant restaurant = new Restaurant();
        restaurant.setOwner(owner);
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddressLine1(request.getAddressLine1());
        restaurant.setCity(request.getCity());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setDeliveryFee(request.getDeliveryFee());

        // Set default values
        restaurant.setStatus(RestaurantStatus.OPEN);
        restaurant.setRatingAvg(0.0);

        // Removed logoUrl because RestaurantRequest does not have getLogoUrl()

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return convertToResponse(savedRestaurant);
    }

    /**
     * Get all restaurants with pagination
     */
    public Page<RestaurantResponse> getAllRestaurants(Pageable pageable) {
        log.info("Getting all restaurants with pagination");

        return restaurantRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    /**
     * Get restaurant by ID
     */
    public RestaurantResponse getRestaurantById(Long id) {
        log.info("Getting restaurant by id: {}", id);

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found with id: " + id));

        return convertToResponse(restaurant);
    }

    /**
     * Update restaurant status (OPEN/CLOSED)
     */
    @Transactional
    public RestaurantResponse updateRestaurantStatus(
            Long id,
            RestaurantStatus status,
            Long currentUserId
    ) {
        log.info("Updating restaurant status: {} to {}", id, status);

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found with id: " + id));

        // Verify ownership
        if (!restaurant.getOwner().getUser().getId().equals(currentUserId)) {
            throw new RuntimeException(
                    "You don't have permission to update this restaurant"
            );
        }

        restaurant.setStatus(status);

        Restaurant updated = restaurantRepository.save(restaurant);
        return convertToResponse(updated);
    }

    /**
     * Update restaurant details
     */
    @Transactional
    public RestaurantResponse updateRestaurant(
            Long id,
            RestaurantRequest request,
            Long currentUserId
    ) {
        log.info("Updating restaurant: {} by user: {}", id, currentUserId);

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found with id: " + id));

        // Verify ownership
        if (!restaurant.getOwner().getUser().getId().equals(currentUserId)) {
            throw new RuntimeException(
                    "You don't have permission to update this restaurant"
            );
        }

        if (request.getName() != null) {
            restaurant.setName(request.getName());
        }

        if (request.getDescription() != null) {
            restaurant.setDescription(request.getDescription());
        }

        if (request.getAddressLine1() != null) {
            restaurant.setAddressLine1(request.getAddressLine1());
        }

        if (request.getCity() != null) {
            restaurant.setCity(request.getCity());
        }

        if (request.getCuisineType() != null) {
            restaurant.setCuisineType(request.getCuisineType());
        }

        if (request.getDeliveryFee() != null) {
            restaurant.setDeliveryFee(request.getDeliveryFee());
        }

        // Removed logoUrl because RestaurantRequest does not have getLogoUrl()

        Restaurant updated = restaurantRepository.save(restaurant);
        return convertToResponse(updated);
    }

    /**
     * Delete restaurant
     */
    @Transactional
    public void deleteRestaurant(Long id) {
        log.info("Deleting restaurant: {}", id);

        if (!restaurantRepository.existsById(id)) {
            throw new RuntimeException(
                    "Restaurant not found with id: " + id
            );
        }

        restaurantRepository.deleteById(id);
    }

    /**
     * Get restaurants by owner ID
     */
    public Page<RestaurantResponse> getRestaurantsByOwner(
            Long userId,
            Pageable pageable
    ) {
        log.info("Getting restaurants for owner with userId: {}", userId);

        RestaurantOwner owner = ownerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restaurant owner not found for user: " + userId
                        ));

        return restaurantRepository.findByOwnerId(owner.getId(), pageable)
                .map(this::convertToResponse);
    }

    /**
     * Get restaurants by status (OPEN/CLOSED)
     */
    public Page<RestaurantResponse> getRestaurantsByStatus(
            RestaurantStatus status,
            Pageable pageable
    ) {
        log.info("Getting restaurants by status: {}", status);

        return restaurantRepository.findByStatus(status, pageable)
                .map(this::convertToResponse);
    }

    /**
     * Search restaurants by keyword
     */
    public Page<RestaurantResponse> searchRestaurants(
            String keyword,
            Pageable pageable
    ) {
        log.info("Searching restaurants with keyword: {}", keyword);

        return restaurantRepository.searchRestaurants(keyword, pageable)
                .map(this::convertToResponse);
    }

    /**
     * Verify if user owns a restaurant
     */
    public boolean isRestaurantOwner(Long restaurantId, Long userId) {
        try {
            Restaurant restaurant = restaurantRepository.findById(restaurantId)
                    .orElseThrow(() ->
                            new RuntimeException("Restaurant not found"));

            return restaurant.getOwner().getUser().getId().equals(userId);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get first restaurant by owner ID
     */
    public RestaurantResponse getRestaurantByOwnerId(Long userId) {
        log.info("Getting restaurant for owner with userId: {}", userId);

        RestaurantOwner owner = ownerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Restaurant owner not found for user: " + userId
                        ));

        // findByOwnerId(owner.getId()) returns List<Restaurant>
        java.util.List<Restaurant> restaurants =
                restaurantRepository.findByOwnerId(owner.getId());

        if (restaurants.isEmpty()) {
            throw new RuntimeException("Restaurant not found for this owner");
        }

        // Return the first restaurant
        return convertToResponse(restaurants.get(0));
    }

    /**
     * Convert Restaurant entity to RestaurantResponse DTO
     */
    private RestaurantResponse convertToResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .logoUrl(restaurant.getLogoUrl())
                .addressLine1(restaurant.getAddressLine1())
                .city(restaurant.getCity())
                .cuisineType(restaurant.getCuisineType())
                .deliveryFee(restaurant.getDeliveryFee())
                .status(restaurant.getStatus())
                .ratingAvg(restaurant.getRatingAvg())
                .build();
    }
}