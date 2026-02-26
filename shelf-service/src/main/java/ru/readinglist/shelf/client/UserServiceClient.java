package ru.readinglist.shelf.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.readinglist.shared.dto.UserDto;
import ru.readinglist.shared.exception.ServiceUnavailableException;

import java.util.UUID;

/**
 * REST client for communicating with user-service.
 */
@Slf4j
@Service
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(@Value("${services.user.url}") String userServiceUrl,
                             RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl(userServiceUrl).build();
    }

    public UserDto getUserById(UUID userId) {
        log.info("Requesting user from user-service: userId={}", userId);
        return restClient.get()
                .uri("/api/users/{id}/dto", userId)
                .retrieve()
                .onStatus(status -> !status.is2xxSuccessful(), (req, res) -> {
                    log.error("user-service responded {} for userId={}", res.getStatusCode(), userId);
                    throw new ServiceUnavailableException("user-service");
                })
                .body(UserDto.class);
    }
}
