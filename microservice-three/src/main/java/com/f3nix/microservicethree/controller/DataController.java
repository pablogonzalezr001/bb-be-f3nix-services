package com.f3nix.microservicethree.controller;

import com.f3nix.microservicethree.model.*;
import com.f3nix.microservicethree.service.DataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
public class DataController {

    private final DataService dataService;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return dataService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public User getUserById(@PathVariable Long id) {
        return dataService.getUserById(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody User user) {
        return dataService.createUser(user);
    }

    @GetMapping("/users/{userId}/current-credits")
    public List<CurrentCredit> getCurrentCredits(@PathVariable Long userId) {
        return dataService.getCurrentCreditsByUserId(userId);
    }

    @PostMapping("/current-credits")
    @ResponseStatus(HttpStatus.CREATED)
    public CurrentCredit createCurrentCredit(@RequestBody CurrentCredit credit) {
        return dataService.createCurrentCredit(credit);
    }

    @GetMapping("/users/{userId}/offered-credits")
    public List<OfferedCredit> getOfferedCredits(@PathVariable Long userId) {
        return dataService.getOfferedCreditsByUserId(userId);
    }

    @PostMapping("/offered-credits")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferedCredit createOfferedCredit(@RequestBody OfferedCredit credit) {
        return dataService.createOfferedCredit(credit);
    }

    @GetMapping("/current-credits/{creditId}/payments")
    public List<CreditPayment> getPayments(@PathVariable Long creditId) {
        return dataService.getPaymentsByCurrentCreditId(creditId);
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public CreditPayment createPayment(@RequestBody CreditPayment payment) {
        return dataService.createCreditPayment(payment);
    }
}
