package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.OrderNotificationDTO;
import com.utown.utown_backend.dto.request.CheckoutRequest;
import com.utown.utown_backend.dto.response.OrderItemResponse;
import com.utown.utown_backend.dto.response.OrderResponse;
import com.utown.utown_backend.exception.ForbiddenActionException;
import com.utown.utown_backend.exception.InvalidOrderStatusTransitionException;
import com.utown.utown_backend.exception.OrderNotFoundException;
import com.utown.utown_backend.exception.RestaurantClosedException;
import com.utown.utown_backend.exception.RestaurantNotFoundException;
import com.utown.utown_backend.exception.UserNotFoundException;
import com.utown.utown_backend.model.*;
import com.utown.utown_backend.repository.CartRepository;
import com.utown.utown_backend.repository.MenuItemRepository;
import com.utown.utown_backend.repository.OrderRepository;
import com.utown.utown_backend.repository.RestaurantRepository;
import com.utown.utown_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderAuthorizationService authService;
    private final NotificationService notificationService;

    // ==================== PUBLIC API METHODS (return DTOs) ====================

    public Page<OrderResponse> getMyOrders(Pageable pageable, OrderStatus status) {
        User currentUser = getCurrentUser();
        log.info("event=GET_MY_ORDERS userId={} status={}", currentUser.getId(), status);

        if (currentUser.getCustomer() == null) {
            throw new ForbiddenActionException("User is not a customer");
        }

        Long customerId = currentUser.getCustomer().getId();
        Page<Order> orderPage;
        if (status != null) {
            orderPage = orderRepository.findByCustomerIdAndStatus(customerId, status, pageable);
        } else {
            orderPage = orderRepository.findByCustomerId(customerId, pageable);
        }

        return orderPage.map(this::mapToOrderResponse);
    }

    public Page<OrderResponse> getOrdersByRestaurant(Long restaurantId, Pageable pageable, OrderStatus status) {
        User currentUser = getCurrentUser();
        log.info("event=GET_RESTAURANT_ORDERS restaurantId={} userId={} status={}", restaurantId, currentUser.getId(), status);

        if (!authService.canManageRestaurant(restaurantId, currentUser)) {
            throw new ForbiddenActionException("You don't have access to this restaurant's orders");
        }

        Page<Order> orderPage;
        if (status != null) {
            orderPage = orderRepository.findByRestaurantIdAndStatus(restaurantId, status, pageable);
        } else {
            orderPage = orderRepository.findByRestaurantId(restaurantId, pageable);
        }

        return orderPage.map(this::mapToOrderResponse);
    }

    public OrderResponse getOrderById(Long orderId) {
        User currentUser = getCurrentUser();
        log.info("event=GET_ORDER_BY_ID orderId={} userId={}", orderId, currentUser.getId());

        if (!authService.canViewOrder(orderId, currentUser)) {
            throw new ForbiddenActionException("Access denied to this order");
        }

        Order order = getOrderEntityById(orderId);
        return mapToOrderResponse(order);
    }

    public Page<OrderResponse> getAllOrders(Pageable pageable, OrderStatus status) {
        User currentUser = getCurrentUser();
        log.info("event=GET_ALL_ORDERS status={} adminId={}", status, currentUser.getId());

        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new ForbiddenActionException("Only admins can view all orders");
        }

        Page<Order> orderPage;
        if (status != null) {
            orderPage = orderRepository.findByStatus(status, pageable);
        } else {
            orderPage = orderRepository.findAll(pageable);
        }

        return orderPage.map(this::mapToOrderResponse);
    }

    @Transactional
    public OrderResponse checkout(CheckoutRequest request) {
        User currentUser = getCurrentUser();
        log.info("event=CHECKOUT_START userId={} restaurantId={}", currentUser.getId(), request.getRestaurantId());

        if (currentUser.getCustomer() == null) {
            throw new ForbiddenActionException("User is not a customer");
        }

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException(request.getRestaurantId()));

        if (restaurant.getStatus() == RestaurantStatus.CLOSED) {
            log.warn("event=CHECKOUT_RESTAURANT_CLOSED restaurantId={}", request.getRestaurantId());
            throw new RestaurantClosedException("Restaurant is currently closed");
        }

        Cart cart = cartRepository.findByCustomerId(currentUser.getCustomer().getId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setCustomer(currentUser.getCustomer());
        order.setRestaurant(restaurant);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setDeliveryAddress(request.getDeliveryAddress());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemEntity cartItem : cart.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(cartItem.getMenuItem().getId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            if (!menuItem.getRestaurant().getId().equals(request.getRestaurantId())) {
                throw new RuntimeException("Menu item does not belong to this restaurant");
            }
            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {
                throw new RuntimeException("Menu item is unavailable: " + menuItem.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtOrderTime(menuItem.getPrice());

            BigDecimal subtotal = menuItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            order.getOrderItems().add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        log.info("event=ORDER_CREATED orderId={} customerId={} restaurantId={} status={}",
                savedOrder.getId(), savedOrder.getCustomer().getId(),
                savedOrder.getRestaurant().getId(), savedOrder.getStatus());

        try {
            notificationService.sendNewOrder(restaurant.getId(), toNotificationDTO(savedOrder));
        } catch (Exception ex) {
            log.error("event=ORDER_NOTIFICATION_FAILED orderId={} restaurantId={} message={}",
                    savedOrder.getId(), restaurant.getId(), ex.getMessage());
        }

        return mapToOrderResponse(savedOrder);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        User currentUser = getCurrentUser();
        log.info("event=UPDATE_ORDER_STATUS_REQUEST orderId={} newStatus={} userId={}", orderId, newStatus, currentUser.getId());

        Order order = getOrderEntityById(orderId);
        Long restaurantId = order.getRestaurant().getId();

        if (!authService.canManageRestaurant(restaurantId, currentUser)) {
            throw new ForbiddenActionException("You don't have permission to update this order");
        }

        OrderStatus oldStatus = order.getStatus();
        if (oldStatus == OrderStatus.CANCELLED || oldStatus == OrderStatus.DELIVERED) {
            throw new InvalidOrderStatusTransitionException(oldStatus.name(), newStatus.name());
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);

        log.info("event=ORDER_STATUS_CHANGED orderId={} customerId={} restaurantId={} oldStatus={} newStatus={}",
                updated.getId(), updated.getCustomer().getId(), updated.getRestaurant().getId(), oldStatus, newStatus);

        try {
            notificationService.sendOrderStatusUpdate(updated.getCustomer().getId(), toNotificationDTO(updated));
        } catch (Exception ex) {
            log.error("event=ORDER_STATUS_NOTIFICATION_FAILED orderId={} customerId={} message={}",
                    updated.getId(), updated.getCustomer().getId(), ex.getMessage());
        }

        return mapToOrderResponse(updated);
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        User currentUser = getCurrentUser();
        log.info("event=CANCEL_ORDER_REQUEST orderId={} userId={}", orderId, currentUser.getId());

        Order order = getOrderEntityById(orderId);

        if (!order.getCustomer().getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenActionException("You can only cancel your own orders");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStatusTransitionException(order.getStatus().name(), OrderStatus.CANCELLED.name());
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        Order cancelled = orderRepository.save(order);

        log.info("event=ORDER_CANCELLED orderId={} customerId={} restaurantId={} oldStatus={} newStatus={}",
                cancelled.getId(), cancelled.getCustomer().getId(), cancelled.getRestaurant().getId(), oldStatus, OrderStatus.CANCELLED);

        try {
            notificationService.sendOrderStatusUpdate(cancelled.getCustomer().getId(), toNotificationDTO(cancelled));
        } catch (Exception ex) {
            log.error("event=ORDER_CANCELLATION_NOTIFICATION_FAILED orderId={} customerId={} message={}",
                    cancelled.getId(), cancelled.getCustomer().getId(), ex.getMessage());
        }

        return mapToOrderResponse(cancelled);
    }

    // ==================== INTERNAL METHODS ====================

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("No authenticated user found");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof User) {
            return (User) principal;
        }
        throw new RuntimeException("Unable to extract User from authentication");
    }

    private Order getOrderEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private OrderNotificationDTO toNotificationDTO(Order order) {
        return OrderNotificationDTO.builder()
                .orderId(order.getId())
                .restaurantId(order.getRestaurant().getId())
                .customerId(order.getCustomer().getId())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getOrderItems().stream().map(this::mapToOrderItemResponse).toList())
                .build();
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItem().getId())
                .menuItemName(item.getMenuItem().getName())
                .quantity(item.getQuantity())
                .price(item.getPriceAtOrderTime())
                .subtotal(item.getPriceAtOrderTime().multiply(BigDecimal.valueOf(item.getQuantity())))
                .build();
    }

    // ==================== LEGACY / REPORTING METHODS ====================

    public List<Order> getOrdersByRestaurantAndStatuses(Long restaurantId, List<OrderStatus> statuses) {
        log.info("event=GET_RESTAURANT_ORDERS_BY_STATUSES restaurantId={} statuses={}", restaurantId, statuses);
        return orderRepository.findOrdersByRestaurantAndStatuses(restaurantId, statuses);
    }

    public List<Order> getOrdersBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        User currentUser = getCurrentUser();
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new ForbiddenActionException("Only admins can access date range reports");
        }
        log.info("event=GET_ORDERS_BETWEEN_DATES startDate={} endDate={}", startDate, endDate);
        return orderRepository.findOrdersBetweenDates(startDate, endDate);
    }

    public Long countDeliveredOrdersByRestaurant(Long restaurantId) {
        User currentUser = getCurrentUser();
        if (!authService.canManageRestaurant(restaurantId, currentUser)) {
            throw new ForbiddenActionException("Access denied to this restaurant's stats");
        }
        log.info("event=COUNT_DELIVERED_ORDERS restaurantId={}", restaurantId);
        return orderRepository.countDeliveredOrdersByRestaurant(restaurantId);
    }
}