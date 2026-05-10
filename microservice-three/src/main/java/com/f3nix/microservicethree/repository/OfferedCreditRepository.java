package com.f3nix.microservicethree.repository;

import com.f3nix.microservicethree.model.OfferedCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OfferedCreditRepository extends JpaRepository<OfferedCredit, Long> {
    List<OfferedCredit> findByUserId(Long userId);
}
