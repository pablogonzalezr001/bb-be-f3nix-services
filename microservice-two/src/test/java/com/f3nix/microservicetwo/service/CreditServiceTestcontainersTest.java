package com.f3nix.microservicetwo.service;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.concurrent.TimeoutException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Testcontainers
@SpringBootTest
public class CreditServiceTestcontainersTest {

    @Container
    static GenericContainer<?> wiremockContainer = new GenericContainer<>("wiremock/wiremock:latest")
            .withExposedPorts(8080);

    @Autowired
    private CreditService creditService;

    @DynamicPropertySource
    static void overrideWebClientBaseUrl(DynamicPropertyRegistry registry) {
        registry.add("microservice-three.url", () -> "http://" + wiremockContainer.getHost() + ":" + wiremockContainer.getMappedPort(8080));
    }

    @BeforeEach
    void setupWireMock() {
        WireMock.configureFor(wiremockContainer.getHost(), wiremockContainer.getMappedPort(8080));
        WireMock.reset();
    }

    @Test
    void testGetOfferedCredits_Success() {
        stubFor(get(urlEqualTo("/api/data/users/1/offered-credits"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\": 1, \"userId\": 1, \"amount\": 20000.0, \"interestRate\": 5.5}]")));

        StepVerifier.create(creditService.getOfferedCredits(1L))
                .expectNextMatches(dto -> dto.getId().equals(1L) && dto.getAmount().compareTo(BigDecimal.valueOf(20000.0)) == 0)
                .verifyComplete();
    }

    @Test
    void testGetOfferedCredits_404NotFound() {
        stubFor(get(urlEqualTo("/api/data/users/99/offered-credits"))
                .willReturn(aResponse().withStatus(404)));

        StepVerifier.create(creditService.getOfferedCredits(99L))
                .expectErrorMatches(throwable -> throwable instanceof WebClientResponseException.NotFound)
                .verify();
    }

    @Test
    void testGetOfferedCredits_500RetrySuccess() {
        stubFor(get(urlEqualTo("/api/data/users/2/offered-credits"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("Attempt 2"));

        stubFor(get(urlEqualTo("/api/data/users/2/offered-credits"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Attempt 2")
                .willReturn(aResponse().withStatus(502))
                .willSetStateTo("Attempt 3"));

        stubFor(get(urlEqualTo("/api/data/users/2/offered-credits"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Attempt 3")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\": 2, \"userId\": 2, \"amount\": 10000.0, \"interestRate\": 6.0}]")));

        StepVerifier.create(creditService.getOfferedCredits(2L))
                .expectNextMatches(dto -> dto.getId().equals(2L) && dto.getAmount().compareTo(BigDecimal.valueOf(10000.0)) == 0)
                .verifyComplete();
        
        verify(3, getRequestedFor(urlEqualTo("/api/data/users/2/offered-credits")));
    }

    @Test
    void testGetOfferedCredits_Timeout() {
        stubFor(get(urlEqualTo("/api/data/users/3/offered-credits"))
                .willReturn(aResponse()
                        .withFixedDelay(5000)
                        .withStatus(200)));

        StepVerifier.create(creditService.getOfferedCredits(3L))
                .expectError(TimeoutException.class)
                .verify();
    }

    @Test
    void testGetOfferedCredits_NetworkFault() {
        stubFor(get(urlEqualTo("/api/data/users/4/offered-credits"))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        StepVerifier.create(creditService.getOfferedCredits(4L))
                .expectError()
                .verify();
    }

    @Test
    void testGetOfferedCredits_IncompletePayload() {
        stubFor(get(urlEqualTo("/api/data/users/5/offered-credits"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\": \"WRONG_TYPE\"}]")));

        StepVerifier.create(creditService.getOfferedCredits(5L))
                .expectError()
                .verify();
    }
}
