package com.utown.utown_backend.repository;

import com.utown.utown_backend.model.RestaurantOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestaurantOwnerRepository extends JpaRepository<RestaurantOwner, Long> {

    Optional<RestaurantOwner> findByUserId(Long userId);
}
