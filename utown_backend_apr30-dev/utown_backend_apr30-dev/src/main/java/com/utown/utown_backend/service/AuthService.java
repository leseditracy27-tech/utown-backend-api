package com.utown.utown_backend.service;

import com.utown.utown_backend.dto.request.LoginRequest;
import com.utown.utown_backend.dto.request.RegisterRequest;
import com.utown.utown_backend.dto.response.AuthResponse;
import com.utown.utown_backend.model.Customer;
import com.utown.utown_backend.model.RestaurantOwner;
import com.utown.utown_backend.model.Role;
import com.utown.utown_backend.model.User;
import com.utown.utown_backend.repository.CustomerRepository;
import com.utown.utown_backend.repository.RestaurantOwnerRepository;
import com.utown.utown_backend.repository.UserRepository;
import com.utown.utown_backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantOwnerRepository restaurantOwnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check if user already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // ✅ FIX: Map RESTAURANT_OWNER to RESTAURANT_OWNER for Spring Security
        if (request.getRole().equals("RESTAURANT_OWNER")) {
            user.setRole(Role.RESTAURANT_OWNER);
            log.info("Mapping RESTAURANT_OWNER to RESTAURANT_OWNER for user: {}", request.getEmail());
        } else {
            user.setRole(Role.valueOf(request.getRole()));
        }

        User savedUser = userRepository.save(user);

        // Create role-specific entity based on requested role (not mapped role)
        if (request.getRole().equals("CUSTOMER")) {
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setFirstName(request.getFirstName());
            customer.setLastName(request.getLastName());
            if (request.getPhone() != null) {
                customer.setPhone(request.getPhone());
            }
            customerRepository.save(customer);
            log.info("Created Customer entity for user: {}", savedUser.getEmail());

        } else if (request.getRole().equals("RESTAURANT_OWNER")) {
            RestaurantOwner owner = new RestaurantOwner();
            owner.setUser(savedUser);
            owner.setBusinessName(request.getBusinessName());
            if (request.getBusinessLicense() != null) {
                owner.setBusinessLicense(request.getBusinessLicense());
            }
            restaurantOwnerRepository.save(owner);
            log.info("Created RestaurantOwner entity for user: {}", savedUser.getEmail());
        }

        // Generate tokens
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Build user info for response
        AuthResponse.UserInfo userInfo = AuthResponse.UserInfo.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .loyaltyPoints(0)
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userInfo)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Logging in user: {}", request.getEmail());

        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Get user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Build UserDetails for token generation
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        // Generate tokens
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Get customer details if user is a customer
        String firstName = null;
        String lastName = null;
        Integer loyaltyPoints = 0;

        if (user.getRole() == Role.CUSTOMER && user.getCustomer() != null) {
            firstName = user.getCustomer().getFirstName();
            lastName = user.getCustomer().getLastName();
            if (user.getCustomer().getLoyaltyPoints() != null) {
                loyaltyPoints = user.getCustomer().getLoyaltyPoints();
            }
        }

        // Build user info for response
        AuthResponse.UserInfo userInfo = AuthResponse.UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .firstName(firstName)
                .lastName(lastName)
                .loyaltyPoints(loyaltyPoints)
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userInfo)
                .build();
    }

    public AuthResponse refreshToken(String refreshToken) {
        log.info("Refreshing access token");

        // Extract email from refresh token
        String email = jwtService.extractEmail(refreshToken);

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Build UserDetails for validation
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        // Validate refresh token
        if (!jwtService.validateToken(refreshToken, userDetails)) {
            throw new RuntimeException("Invalid or expired refresh token");
        }

        // Generate new access token
        String newAccessToken = jwtService.generateToken(userDetails);

        // Get customer details if user is a customer
        String firstName = null;
        String lastName = null;
        Integer loyaltyPoints = 0;

        if (user.getRole() == Role.CUSTOMER && user.getCustomer() != null) {
            firstName = user.getCustomer().getFirstName();
            lastName = user.getCustomer().getLastName();
            if (user.getCustomer().getLoyaltyPoints() != null) {
                loyaltyPoints = user.getCustomer().getLoyaltyPoints();
            }
        }

        // Build user info for response
        AuthResponse.UserInfo userInfo = AuthResponse.UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .firstName(firstName)
                .lastName(lastName)
                .loyaltyPoints(loyaltyPoints)
                .build();

        // Return response with new access token
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .user(userInfo)
                .build();
    }
}