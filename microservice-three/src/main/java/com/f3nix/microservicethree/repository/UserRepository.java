package com.f3nix.microservicethree.repository;

import com.f3nix.microservicethree.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
