package com.f3nix.microservicethree.repository;

import com.f3nix.microservicethree.model.CurrentCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CurrentCreditRepository extends JpaRepository<CurrentCredit, Long> {
    List<CurrentCredit> findByUserId(Long userId);
}
