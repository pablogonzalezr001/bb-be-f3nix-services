package com.f3nix.microserviceone.controller;

import com.f3nix.microserviceone.dto.CurrentCreditDto;
import com.f3nix.microserviceone.dto.UserDto;
import com.f3nix.microserviceone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ms1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Flux<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public Mono<UserDto> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserDto> createUser(@RequestBody UserDto userDto) {
        return userService.createUser(userDto);
    }

    @GetMapping("/{userId}/current-credits")
    public Flux<CurrentCreditDto> getCurrentCredits(@PathVariable Long userId) {
        return userService.getCurrentCredits(userId);
    }
}
