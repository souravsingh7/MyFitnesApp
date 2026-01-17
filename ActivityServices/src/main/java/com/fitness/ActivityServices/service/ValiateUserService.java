package com.fitness.ActivityServices.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class ValiateUserService {
    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId){
        return Boolean.TRUE.equals(userServiceWebClient.get()
                .uri("api/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .block());
    }

}
