package com.f3nix.microservicethree.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfferedCreditDto {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private BigDecimal interestRate;
}
