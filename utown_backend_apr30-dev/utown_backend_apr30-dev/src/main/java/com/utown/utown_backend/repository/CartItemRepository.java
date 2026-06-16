package com.utown.utown_backend.repository;

import com.utown.utown_backend.model.CartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository
        extends JpaRepository<CartItemEntity, Long> {
}