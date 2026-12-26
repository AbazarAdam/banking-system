package com.bankingsystem.dto.TransactionDtos;

import com.bankingsystem.model.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDto {
    private String transactionId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private LocalDateTime transactionDate;
}
