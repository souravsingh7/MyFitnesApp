package com.fitness.UserService.service;

import com.fitness.UserService.Model.UserModel;
import com.fitness.UserService.dto.LoginRequest;
import com.fitness.UserService.dto.LoginResponse;
import com.fitness.UserService.dto.RegisterUser;
import com.fitness.UserService.dto.UserResponse;
import com.fitness.UserService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServices {

    private final UserRepository userRepository;
    private final KeycloakUserService keycloakUserService;

    @Transactional
    public UserResponse saveUser(RegisterUser registerUser) {
        String keycloakUserId = null;

        try {

            if (userRepository.existsByEmail(registerUser.getEmail())) {
                throw new RuntimeException("Email already exists");
            }

            log.info("Registering new user: {}", registerUser.getEmail());


            keycloakUserId = keycloakUserService.createUser(
                    registerUser.getEmail(),
                    registerUser.getEmail(),
                    registerUser.getFirstName(),
                    registerUser.getLastName(),
                    registerUser.getPassword()
            );

            log.info("User created in Keycloak with ID: {}", keycloakUserId);


            UserModel userModel = new UserModel();
            userModel.setId(keycloakUserId);
            userModel.setFirstName(registerUser.getFirstName());
            userModel.setLastName(registerUser.getLastName());
            userModel.setEmail(registerUser.getEmail());


            UserModel savedUser = userRepository.save(userModel);
            log.info("User saved to database: {}", savedUser.getId());


            UserResponse userResponse = new UserResponse();
            userResponse.setId(savedUser.getId());
            userResponse.setFirstName(savedUser.getFirstName());
            userResponse.setLastName(savedUser.getLastName());
            userResponse.setEmail(savedUser.getEmail());

            return userResponse;

        } catch (Exception e) {
            log.error("Error registering user: {}", e.getMessage(), e);
            if (keycloakUserId != null) {
                try {
                    log.warn("Rolling back - deleting user from Keycloak: {}", keycloakUserId);
                    keycloakUserService.deleteUser(keycloakUserId);
                } catch (Exception ex) {
                    log.error("Failed to rollback Keycloak user: {}", ex.getMessage(), ex);
                }
            }

            throw new RuntimeException("User registration failed: " + e.getMessage(), e);
        }
    }

    public UserResponse getUserByID(String userid) {
        log.info("Fetching user by ID: {}", userid);

        UserModel user = userRepository.findById(userid)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        UserResponse userResponse = new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());


        return userResponse;
    }

    public Boolean validateUser(String userid) {
        return userRepository.existsById(userid);
    }

    public LoginResponse loginUser(LoginRequest loginRequest) {
        try {
            log.info("Login attempt for user: {}", loginRequest.getEmail());

            // 1. Authenticate with Keycloak and get tokens
            Map<String, Object> keycloakResponse = keycloakUserService.loginUser(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
            );

            // 2. Get user from Keycloak
            UserRepresentation keycloakUser = keycloakUserService.getUserByEmail(loginRequest.getEmail());


            UserModel user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found in database"));

            // 4. Build response
            return LoginResponse.builder()
                    .accessToken((String) keycloakResponse.get("access_token"))
                    .refreshToken((String) keycloakResponse.get("refresh_token"))
                    .tokenType((String) keycloakResponse.get("token_type"))
                    .expiresIn((Integer) keycloakResponse.get("expires_in"))
                    .userId(user.getId())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .build();

        } catch (Exception e) {
            log.error("Login failed for user: {}", loginRequest.getEmail(), e);
            throw new RuntimeException("Invalid email or password");
        }
    }
}