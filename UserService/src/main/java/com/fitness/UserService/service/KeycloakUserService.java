package com.fitness.UserService.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.ws.rs.core.Response;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakUserService {

    private final Keycloak keycloak;

    private final WebClient webClient;

    @Value("${keycloak.target-realm}")
    private String targetRealm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    @Value("${keycloak.token-uri}")
    private String tokenUrl;

    /**
     * CHANGED: Updated to use WebClient instead of RestTemplate
     * Authenticate user and get JWT tokens from Keycloak
     */
    public Map<String, Object> loginUser(String email, String password) {
        try {
            // Prepare form data for token request
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "password");
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("username", email);
            body.add("password", password);

            log.info("Authenticating user with Keycloak: {}", email);


            Map<String, Object> response = webClient.post()
                    .uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(body))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            log.info("User authenticated successfully: {}", email);
            return response;

        } catch (Exception e) {
            log.error("Error authenticating user: {}", e.getMessage(), e);
            throw new RuntimeException("Invalid email or password");
        }
    }


    public UserRepresentation getUserByEmail(String email) {
        try {
            UsersResource usersResource = keycloak.realm(targetRealm).users();
            var users = usersResource.search(email, true);

            if (users.isEmpty()) {
                throw new RuntimeException("User not found in Keycloak");
            }

            return users.get(0);
        } catch (Exception e) {
            log.error("Error fetching user from Keycloak: {}", e.getMessage(), e);
            throw new RuntimeException("User not found");
        }
    }


    public String createUser(String username, String email, String firstName,
                             String lastName, String password) {
        try {
            UsersResource usersResource = keycloak.realm(targetRealm).users();

            UserRepresentation user = new UserRepresentation();
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(true);

            Response response = usersResource.create(user);

            if (response.getStatus() == 201) {
                String userId = extractUserIdFromResponse(response);
                setUserPassword(usersResource, userId, password);
                response.close();
                return userId;
            } else {
                String errorMsg = response.readEntity(String.class);
                response.close();
                throw new RuntimeException("Failed to create user: " + errorMsg);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating user in Keycloak: " + e.getMessage(), e);
        }
    }


    private void setUserPassword(UsersResource usersResource, String userId, String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        usersResource.get(userId).resetPassword(credential);
    }


    private String extractUserIdFromResponse(Response response) {
        String location = response.getHeaderString("Location");
        return location.substring(location.lastIndexOf("/") + 1);
    }


    public void deleteUser(String userId) {
        keycloak.realm(targetRealm).users().get(userId).remove();
    }
}