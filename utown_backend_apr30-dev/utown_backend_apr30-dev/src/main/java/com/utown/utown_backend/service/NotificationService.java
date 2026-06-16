package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.OrderNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String RESTAURANT_TOPIC = "/topic/restaurants/%d/orders";
    private static final String CUSTOMER_TOPIC = "/topic/customers/%d/orders";

    public void sendNewOrder(Long restaurantId, OrderNotificationDTO orderPayload) {
        if (orderPayload == null) return;

        try {
            log.info("Sending new order notification to restaurant {}: orderId={}",
                    restaurantId, orderPayload.getOrderId());

            messagingTemplate.convertAndSend(
                    String.format(RESTAURANT_TOPIC, restaurantId),
                    orderPayload
            );

        } catch (Exception e) {
            log.error("Failed to send new order notification", e);
        }
    }

    public void sendOrderStatusUpdate(Long customerId, OrderNotificationDTO orderPayload) {
        if (orderPayload == null) return;

        try {
            log.info("Sending order status update to customer {}: orderId={}, status={}",
                    customerId, orderPayload.getOrderId(), orderPayload.getStatus());

            messagingTemplate.convertAndSend(
                    String.format(CUSTOMER_TOPIC, customerId),
                    orderPayload
            );

        } catch (Exception e) {
            log.error("Failed to send order status update", e);
        }
    }
}