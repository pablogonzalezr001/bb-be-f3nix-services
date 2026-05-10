package com.f3nix.microservicethree.service;

import com.f3nix.microservicethree.model.*;
import com.f3nix.microservicethree.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataService {

    private final UserRepository userRepository;
    private final CurrentCreditRepository currentCreditRepository;
    private final OfferedCreditRepository offeredCreditRepository;
    private final CreditPaymentRepository creditPaymentRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public List<CurrentCredit> getCurrentCreditsByUserId(Long userId) {
        return currentCreditRepository.findByUserId(userId);
    }

    public CurrentCredit createCurrentCredit(CurrentCredit currentCredit) {
        return currentCreditRepository.save(currentCredit);
    }

    public List<OfferedCredit> getOfferedCreditsByUserId(Long userId) {
        return offeredCreditRepository.findByUserId(userId);
    }

    public OfferedCredit createOfferedCredit(OfferedCredit offeredCredit) {
        return offeredCreditRepository.save(offeredCredit);
    }

    public List<CreditPayment> getPaymentsByCurrentCreditId(Long creditId) {
        return creditPaymentRepository.findByCurrentCreditId(creditId);
    }

    public CreditPayment createCreditPayment(CreditPayment payment) {
        return creditPaymentRepository.save(payment);
    }
}
