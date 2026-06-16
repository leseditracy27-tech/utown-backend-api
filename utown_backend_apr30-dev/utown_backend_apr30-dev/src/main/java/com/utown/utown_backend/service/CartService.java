package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.CartItem;
import com.utown.utown_backend.model.Cart;
import com.utown.utown_backend.model.CartItemEntity;
import com.utown.utown_backend.model.Customer;
import com.utown.utown_backend.model.MenuItem;
import com.utown.utown_backend.repository.CartItemRepository;
import com.utown.utown_backend.repository.CartRepository;
import com.utown.utown_backend.repository.CustomerRepository;
import com.utown.utown_backend.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.utown.utown_backend.dto.request.AddToCartRequest;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final MenuItemRepository menuItemRepository;

    private Cart getOrCreateCart(Long userId) {

        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        return cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setCustomer(customer);
                    return cartRepository.save(cart);
                });
    }
    public void addItem(Long userId, AddToCartRequest request) {

        Cart cart = getOrCreateCart(userId);

        MenuItem menuItem = menuItemRepository.findById(
                request.getMenuItemId()
        ).orElseThrow(() ->
                new RuntimeException("Menu item not found"));

        Optional<CartItemEntity> existingItem =
                cart.getItems()
                        .stream()
                        .filter(item ->
                                item.getMenuItem()
                                        .getId()
                                        .equals(request.getMenuItemId()))
                        .findFirst();

        if (existingItem.isPresent()) {

            CartItemEntity item = existingItem.get();

            item.setQuantity(
                    item.getQuantity() + request.getQuantity()
            );

            item.setSubtotal(
                    item.getPrice().multiply(
                            BigDecimal.valueOf(item.getQuantity())
                    )
            );

            cartItemRepository.save(item);

        } else {

            CartItemEntity item = new CartItemEntity();

            item.setCart(cart);
            item.setMenuItem(menuItem);
            item.setQuantity(request.getQuantity());
            item.setPrice(menuItem.getPrice());

            item.setSubtotal(
                    menuItem.getPrice().multiply(
                            BigDecimal.valueOf(request.getQuantity())
                    )
            );

            cart.getItems().add(item);

            cartItemRepository.save(item);
        }
    }



    public List<CartItem> getCartItems(Long userId) {

        Cart cart = getOrCreateCart(userId);

        return cart.getItems()
                .stream()
                .map(item -> CartItem.builder()
                        .menuItemId(item.getMenuItem().getId())
                        .name(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalAmount(Long userId) {

        Cart cart = getOrCreateCart(userId);

        return cart.getItems()
                .stream()
                .map(CartItemEntity::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void removeItem(Long userId, Long menuItemId) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems().removeIf(item ->
                item.getMenuItem()
                        .getId()
                        .equals(menuItemId));

        cartRepository.save(cart);
    }

    public void updateQuantity(
            Long userId,
            Long menuItemId,
            Integer quantity) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems()
                .stream()
                .filter(item ->
                        item.getMenuItem()
                                .getId()
                                .equals(menuItemId))
                .findFirst()
                .ifPresent(item -> {

                    item.setQuantity(quantity);

                    item.setSubtotal(
                            item.getPrice().multiply(
                                    BigDecimal.valueOf(quantity)
                            )
                    );

                    cartItemRepository.save(item);
                });
    }

    public void clearCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems().clear();

        cartRepository.save(cart);
    }
}