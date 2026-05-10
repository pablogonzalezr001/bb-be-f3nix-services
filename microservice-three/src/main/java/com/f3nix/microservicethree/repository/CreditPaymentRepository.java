package com.f3nix.microservicethree.repository;

import com.f3nix.microservicethree.model.CreditPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CreditPaymentRepository extends JpaRepository<CreditPayment, Long> {
    List<CreditPayment> findByCurrentCreditId(Long currentCreditId);
}
