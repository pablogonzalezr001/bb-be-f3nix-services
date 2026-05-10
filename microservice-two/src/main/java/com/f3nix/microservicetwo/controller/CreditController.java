package com.f3nix.microservicetwo.controller;

import com.f3nix.microservicetwo.dto.CreditPaymentDto;
import com.f3nix.microservicetwo.dto.OfferedCreditDto;
import com.f3nix.microservicetwo.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ms2")
@RequiredArgsConstructor
public class CreditController {

    private final CreditService creditService;

    @GetMapping("/users/{userId}/offered-credits")
    public Flux<OfferedCreditDto> getOfferedCredits(@PathVariable Long userId) {
        return creditService.getOfferedCredits(userId);
    }

    @PostMapping("/offered-credits")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<OfferedCreditDto> createOfferedCredit(@RequestBody OfferedCreditDto dto) {
        return creditService.createOfferedCredit(dto);
    }

    @GetMapping("/current-credits/{creditId}/payments")
    public Flux<CreditPaymentDto> getPayments(@PathVariable Long creditId) {
        return creditService.getPayments(creditId);
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CreditPaymentDto> createPayment(@RequestBody CreditPaymentDto dto) {
        return creditService.createPayment(dto);
    }
}
