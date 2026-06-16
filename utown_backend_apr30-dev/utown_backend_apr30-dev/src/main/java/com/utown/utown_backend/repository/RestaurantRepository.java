package com.utown.utown_backend.repository;

import com.utown.utown_backend.model.Restaurant;
import com.utown.utown_backend.model.RestaurantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // =========================================================
    // FIND RESTAURANTS BY STATUS (OPEN / CLOSED)
    // =========================================================
    Page<Restaurant> findByStatus(RestaurantStatus status, Pageable pageable);

    // =========================================================
    // FIND RESTAURANTS BY CITY AND STATUS
    // =========================================================
    Page<Restaurant> findByCityAndStatus(
            String city,
            RestaurantStatus status,
            Pageable pageable
    );

    // =========================================================
    // FIND RESTAURANTS BY CUISINE TYPE AND STATUS
    // =========================================================
    Page<Restaurant> findByCuisineTypeAndStatus(
            String cuisineType,
            RestaurantStatus status,
            Pageable pageable
    );

    // =========================================================
    // SEARCH RESTAURANTS BY NAME, CUISINE TYPE, OR CITY
    // =========================================================
    @Query("SELECT r FROM Restaurant r WHERE " +
            "LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(r.cuisineType) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(r.city) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Restaurant> searchRestaurants(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // =========================================================
    // FIND ACTIVE RESTAURANT BY ID
    // =========================================================
    Optional<Restaurant> findByIdAndIsActiveTrue(Long id);

    // =========================================================
    // FIND ALL RESTAURANTS FOR AN OWNER
    // =========================================================
    List<Restaurant> findByOwnerId(Long ownerId);

    // =========================================================
    // FIND RESTAURANTS FOR AN OWNER WITH PAGINATION
    // (Required by RestaurantService)
    // =========================================================
    Page<Restaurant> findByOwnerId(Long ownerId, Pageable pageable);

    // =========================================================
    // GET AVERAGE RATING ACROSS ALL RESTAURANTS
    // =========================================================
    @Query("SELECT AVG(r.ratingAvg) FROM Restaurant r")
    Double getAverageRating();
}