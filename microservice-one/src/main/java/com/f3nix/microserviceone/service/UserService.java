package com.f3nix.microserviceone.service;

import com.f3nix.microserviceone.dto.CurrentCreditDto;
import com.f3nix.microserviceone.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class UserService {

    private final WebClient webClient;

    private Retry retryPolicy() {
        return Retry.backoff(3, Duration.ofSeconds(1))
                .filter(throwable -> throwable instanceof WebClientResponseException && 
                                     ((WebClientResponseException) throwable).getStatusCode().is5xxServerError());
    }

    public Flux<UserDto> getAllUsers() {
        return webClient.get()
                .uri("/api/data/users")
                .retrieve()
                .bodyToFlux(UserDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Mono<UserDto> getUserById(Long id) {
        return webClient.get()
                .uri("/api/data/users/{id}", id)
                .retrieve()
                .bodyToMono(UserDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Mono<UserDto> createUser(UserDto userDto) {
        return webClient.post()
                .uri("/api/data/users")
                .bodyValue(userDto)
                .retrieve()
                .bodyToMono(UserDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Flux<CurrentCreditDto> getCurrentCredits(Long userId) {
        return webClient.get()
                .uri("/api/data/users/{userId}/current-credits", userId)
                .retrieve()
                .bodyToFlux(CurrentCreditDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }
}
