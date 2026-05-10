package com.f3nix.microservicethree.service;

import com.f3nix.microservicethree.dto.UserDto;
import com.f3nix.microservicethree.model.User;
import com.f3nix.microservicethree.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataServiceJUnitTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DataService dataService;

    @Test
    void testGetUserById_Mockito() {
        User user = new User();
        user.setId(1L);
        user.setName("JUnit User");
        user.setEmail("junit@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<UserDto> result = dataService.getUserById(1L);
        assertTrue(result.isPresent());
        assertEquals("JUnit User", result.get().getName());
    }

    @Test
    void testCreateUser_Mockito() {
        User user = new User();
        user.setId(1L);
        user.setName("JUnit User");
        user.setEmail("junit@example.com");

        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDto newUser = new UserDto();
        newUser.setName("JUnit User");
        newUser.setEmail("junit@example.com");

        UserDto result = dataService.createUser(newUser);
        assertEquals(1L, result.getId());
        assertEquals("JUnit User", result.getName());
    }
}
