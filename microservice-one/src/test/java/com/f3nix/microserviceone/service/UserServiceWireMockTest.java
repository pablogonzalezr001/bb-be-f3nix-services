package com.f3nix.microserviceone.service;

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

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest
public class UserServiceWireMockTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private UserService userService;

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
    void testGetUserById_EmbeddedWireMock() {
        stubFor(get(urlEqualTo("/api/data/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\": 1, \"name\": \"Embedded User\", \"email\": \"embedded@example.com\"}")));

        StepVerifier.create(userService.getUserById(1L))
                .expectNextMatches(userDto -> userDto.getId().equals(1L) && userDto.getName().equals("Embedded User"))
                .verifyComplete();
    }
}
