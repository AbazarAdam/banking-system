package com.bankingsystem.dto.AccountDtos;

import com.bankingsystem.model.AccountType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountResponseDto {
    private String accountId;
    private String accountNumber;
    private BigDecimal balance;
    private AccountType accountType;
}
