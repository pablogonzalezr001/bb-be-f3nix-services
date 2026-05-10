package com.f3nix.microservicethree.service;

import com.f3nix.microservicethree.dto.UserDto;
import com.f3nix.microservicethree.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
public class DataServiceTestcontainersTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private DataService dataService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testCreateAndGetUser() {
        UserDto newUser = new UserDto();
        newUser.setName("Container User");
        newUser.setEmail("container@example.com");

        UserDto savedUser = dataService.createUser(newUser);
        
        assertNotNull(savedUser.getId());
        assertEquals("Container User", savedUser.getName());

        List<UserDto> allUsers = dataService.getAllUsers();
        assertEquals(1, allUsers.size());
        assertEquals("container@example.com", allUsers.get(0).getEmail());
    }

    @Test
    void testGetUserNotFound() {
        Optional<UserDto> found = dataService.getUserById(999L);
        assertFalse(found.isPresent());
    }
}
