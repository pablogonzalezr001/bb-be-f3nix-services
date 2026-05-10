package com.f3nix.microserviceone.service;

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

import java.util.concurrent.TimeoutException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@Testcontainers
@SpringBootTest
public class UserServiceTestcontainersTest {

    @Container
    static GenericContainer<?> wiremockContainer = new GenericContainer<>("wiremock/wiremock:latest")
            .withExposedPorts(8080);

    @Autowired
    private UserService userService;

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
    void testGetUserById_Success() {
        stubFor(get(urlEqualTo("/api/data/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\": 1, \"name\": \"Juan Perez\", \"email\": \"juan@example.com\"}")));

        StepVerifier.create(userService.getUserById(1L))
                .expectNextMatches(userDto -> userDto.getId().equals(1L) && userDto.getName().equals("Juan Perez"))
                .verifyComplete();
    }

    @Test
    void testGetUserById_404NotFound() {
        stubFor(get(urlEqualTo("/api/data/users/99"))
                .willReturn(aResponse().withStatus(404)));

        StepVerifier.create(userService.getUserById(99L))
                .expectErrorMatches(throwable -> throwable instanceof WebClientResponseException.NotFound)
                .verify();
    }

    @Test
    void testGetUserById_500RetrySuccess() {
        // Scenario: Fail twice, succeed on third try
        stubFor(get(urlEqualTo("/api/data/users/2"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("Attempt 2"));

        stubFor(get(urlEqualTo("/api/data/users/2"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Attempt 2")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("Attempt 3"));

        stubFor(get(urlEqualTo("/api/data/users/2"))
                .inScenario("Retry Scenario")
                .whenScenarioStateIs("Attempt 3")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\": 2, \"name\": \"Maria Lopez\", \"email\": \"maria@example.com\"}")));

        StepVerifier.create(userService.getUserById(2L))
                .expectNextMatches(userDto -> userDto.getId().equals(2L) && userDto.getName().equals("Maria Lopez"))
                .verifyComplete();
        
        // Verify 3 requests were made
        verify(3, getRequestedFor(urlEqualTo("/api/data/users/2")));
    }

    @Test
    void testGetUserById_Timeout() {
        stubFor(get(urlEqualTo("/api/data/users/3"))
                .willReturn(aResponse()
                        .withFixedDelay(5000) // Delay > 2s timeout
                        .withStatus(200)));

        StepVerifier.create(userService.getUserById(3L))
                .expectError(TimeoutException.class)
                .verify();
    }

    @Test
    void testGetUserById_NetworkFault() {
        stubFor(get(urlEqualTo("/api/data/users/4"))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        // Expect retries to exhaust or fail early due to reset
        StepVerifier.create(userService.getUserById(4L))
                .expectError()
                .verify();
    }

    @Test
    void testGetUserById_DeserializationError() {
        stubFor(get(urlEqualTo("/api/data/users/5"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\": \"NOT_A_NUMBER\", \"name\": \"Juan\"}")));

        StepVerifier.create(userService.getUserById(5L))
                .expectError() // Jackson should throw parsing exception
                .verify();
    }

    @Test
    void testGetUserById_ContractEvolution_UnknownFields() {
        // Send JSON with extra fields
        stubFor(get(urlEqualTo("/api/data/users/6"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\": 6, \"name\": \"Carlos\", \"email\": \"carlos@example.com\", \"new_field\": \"unknown\"}")));

        StepVerifier.create(userService.getUserById(6L))
                .expectNextMatches(userDto -> userDto.getId().equals(6L) && userDto.getName().equals("Carlos"))
                .verifyComplete();
    }
}
