package com.bankingsystem.dto.TransactionDtos;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TransactionAnalyticsDto {

    private long totalTransactions;
    private BigDecimal totalCredit;
    private BigDecimal totalDebit;
}