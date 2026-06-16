package com.utown.utown_backend.config;

import com.utown.utown_backend.repository.RestaurantRepository;
import com.utown.utown_backend.repository.UserRepository;
import com.utown.utown_backend.security.JwtService;
import com.utown.utown_backend.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor == null) return message;

                // AUTHENTICATION on CONNECT
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String authHeader = accessor.getFirstNativeHeader("Authorization");
                    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                        log.warn("WebSocket CONNECT failed: missing JWT");
                        throw new AccessDeniedException("Missing JWT");
                    }
                    String token = authHeader.substring(7);
                    String email = jwtService.extractEmail(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                    if (!jwtService.validateToken(token, userDetails)) {
                        log.warn("WebSocket CONNECT failed: invalid JWT for email {}", email);
                        throw new AccessDeniedException("Invalid JWT");
                    }
                    Authentication authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    accessor.setUser(authentication);
                    log.debug("WebSocket CONNECT authenticated: {}", email);
                }

                // AUTHORIZATION on SUBSCRIBE
                if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                    Authentication auth = (Authentication) accessor.getUser();
                    if (auth == null) {
                        log.warn("WebSocket SUBSCRIBE denied: no authentication");
                        throw new AccessDeniedException("Not authenticated");
                    }
                    UserDetails userDetails = (UserDetails) auth.getPrincipal();
                    String destination = accessor.getDestination();
                    log.debug("SUBSCRIBE to {}", destination);

                    if (destination != null && destination.startsWith("/topic/customers/")) {
                        String customerIdStr = destination.split("/")[3];
                        Long customerId = Long.parseLong(customerIdStr);
                        if (!isCustomerAllowed(userDetails.getUsername(), customerId)) {
                            log.warn("User {} not allowed to subscribe to customer {}", userDetails.getUsername(), customerId);
                            throw new AccessDeniedException("Forbidden customer subscription");
                        }
                    }

                    if (destination != null && destination.startsWith("/topic/restaurants/")) {
                        String restaurantIdStr = destination.split("/")[3];
                        Long restaurantId = Long.parseLong(restaurantIdStr);
                        if (!isRestaurantAllowed(userDetails.getUsername(), restaurantId)) {
                            log.warn("User {} not allowed to subscribe to restaurant {}", userDetails.getUsername(), restaurantId);
                            throw new AccessDeniedException("Forbidden restaurant subscription");
                        }
                    }
                }
                return message;
            }
        });
    }

    private boolean isCustomerAllowed(String email, Long customerId) {
        return userRepository.findByEmail(email)
                .map(user -> user.getCustomer() != null && user.getCustomer().getId().equals(customerId))
                .orElse(false);
    }

    private boolean isRestaurantAllowed(String email, Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .map(restaurant -> restaurant.getOwner() != null &&
                        restaurant.getOwner().getUser().getEmail().equals(email))
                .orElse(false);
    }
}