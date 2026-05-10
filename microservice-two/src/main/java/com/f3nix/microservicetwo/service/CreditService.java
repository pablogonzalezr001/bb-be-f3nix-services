package com.f3nix.microservicetwo.service;

import com.f3nix.microservicetwo.dto.CreditPaymentDto;
import com.f3nix.microservicetwo.dto.OfferedCreditDto;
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
public class CreditService {

    private final WebClient webClient;

    private Retry retryPolicy() {
        return Retry.backoff(3, Duration.ofSeconds(1))
                .filter(throwable -> throwable instanceof WebClientResponseException && 
                                     ((WebClientResponseException) throwable).getStatusCode().is5xxServerError());
    }

    public Flux<OfferedCreditDto> getOfferedCredits(Long userId) {
        return webClient.get()
                .uri("/api/data/users/{userId}/offered-credits", userId)
                .retrieve()
                .bodyToFlux(OfferedCreditDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Mono<OfferedCreditDto> createOfferedCredit(OfferedCreditDto dto) {
        return webClient.post()
                .uri("/api/data/offered-credits")
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(OfferedCreditDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Flux<CreditPaymentDto> getPayments(Long creditId) {
        return webClient.get()
                .uri("/api/data/current-credits/{creditId}/payments", creditId)
                .retrieve()
                .bodyToFlux(CreditPaymentDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }

    public Mono<CreditPaymentDto> createPayment(CreditPaymentDto dto) {
        return webClient.post()
                .uri("/api/data/payments")
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(CreditPaymentDto.class)
                .timeout(Duration.ofSeconds(2))
                .retryWhen(retryPolicy());
    }
}
