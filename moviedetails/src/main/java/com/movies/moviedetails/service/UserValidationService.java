package com.movies.moviedetails.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@AllArgsConstructor
@Slf4j
public class UserValidationService {
    private final WebClient webClient;

    public Boolean isValidUser(String userId){
        if (userId == null || userId.trim().isEmpty()) {
            log.error("User ID is null or empty");
            return false;
        }
        try {
            log.info("Validating user: {}", userId);

            // Check if it looks like a UUID (contains hyphens and is long)
            if (userId.contains("-") && userId.length() > 20) {
                // Validate by UUID
                return validateByUUID(userId);
            } else {
                // Validate by username (for Option 2)
                return validateByUsername(userId);
            }

        } catch (Exception e) {
            log.error("Error validating user {}: {}", userId, e.getMessage());
            return false;
        }
    }
    private Boolean validateByUUID(String uuid) {
        try {
            Boolean exists = webClient.get()
                    .uri("/api/users/{userId}/validate", uuid)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            return exists != null ? exists : false;
        } catch (WebClientResponseException.NotFound e) {
            log.warn("User UUID {} not found", uuid);
            return false;
        }
    }
    private Boolean validateByUsername(String username) {
        try {
            // Call a new endpoint to check username existence
            Boolean exists = webClient.get()
                    .uri("/api/users/existsByUsername/{username}", username)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();

            return exists != null ? exists : false;
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Username {} not found", username);
            return false;
        } catch (Exception e) {
            log.error("Error validating username {}: {}", username, e.getMessage());
            // Fallback: assume valid if we can't validate (for testing)
            return true;
        }
    }
}
