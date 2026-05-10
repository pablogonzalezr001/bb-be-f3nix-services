package com.f3nix.microservicetwo.service;

import com.f3nix.microservicetwo.dto.OfferedCreditDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreditServiceJUnitTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private CreditService creditService;

    @Test
    void testGetOfferedCredits_Mockito() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), eq(1L))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        OfferedCreditDto expectedDto = new OfferedCreditDto();
        expectedDto.setId(1L);
        expectedDto.setUserId(1L);
        expectedDto.setAmount(BigDecimal.valueOf(20000.0));
        expectedDto.setInterestRate(5.5f);

        when(responseSpec.bodyToFlux(OfferedCreditDto.class)).thenReturn(Flux.just(expectedDto));

        StepVerifier.create(creditService.getOfferedCredits(1L))
                .expectNextMatches(dto -> dto.getId().equals(1L) && dto.getAmount().compareTo(BigDecimal.valueOf(20000.0)) == 0)
                .verifyComplete();
    }
}
