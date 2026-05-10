package com.f3nix.microservicetwo.service;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest
public class CreditServiceWireMockTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private CreditService creditService;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void overrideWebClientBaseUrl(DynamicPropertyRegistry registry) {
        registry.add("microservice-three.url", () -> wireMockServer.baseUrl());
    }

    @BeforeEach
    void resetWireMock() {
        WireMock.reset();
    }

    @Test
    void testGetOfferedCredits_EmbeddedWireMock() {
        stubFor(get(urlEqualTo("/api/data/users/1/offered-credits"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\": 1, \"userId\": 1, \"amount\": 20000.0, \"interestRate\": 5.5}]")));

        StepVerifier.create(creditService.getOfferedCredits(1L))
                .expectNextMatches(dto -> dto.getId().equals(1L) && dto.getAmount().compareTo(BigDecimal.valueOf(20000.0)) == 0)
                .verifyComplete();
    }
}
