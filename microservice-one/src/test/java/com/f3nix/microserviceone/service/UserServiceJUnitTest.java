package com.f3nix.microserviceone.service;

import com.f3nix.microserviceone.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class UserServiceJUnitTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private UserService userService;

    @Test
    void testGetUserById_Mockito() {
        // Mocking WebClient builder chain
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), eq(1L))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        UserDto expectedUser = new UserDto();
        expectedUser.setId(1L);
        expectedUser.setName("Mockito User");
        expectedUser.setEmail("mockito@example.com");

        when(responseSpec.bodyToMono(UserDto.class)).thenReturn(Mono.just(expectedUser));

        StepVerifier.create(userService.getUserById(1L))
                .expectNextMatches(user -> user.getId().equals(1L) && user.getName().equals("Mockito User"))
                .verifyComplete();
    }
}
