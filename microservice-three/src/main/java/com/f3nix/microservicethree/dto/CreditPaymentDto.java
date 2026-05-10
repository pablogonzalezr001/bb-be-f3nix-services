package com.f3nix.microservicethree.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditPaymentDto {
    private Long id;
    private Long currentCreditId;
    private BigDecimal amount;
    private LocalDate paymentDate;
}
