package com.bankingsystem.controller;

import com.bankingsystem.dto.TransactionDtos.TransactionAnalyticsDto;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.TransactionType;
import com.bankingsystem.service.TransactionService;
import com.bankingsystem.service.AccountService;
import com.bankingsystem.security.ResourceAuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final ResourceAuthorizationService resourceAuthorizationService;

    public TransactionController(TransactionService transactionService, AccountService accountService,
                                 ResourceAuthorizationService resourceAuthorizationService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.resourceAuthorizationService = resourceAuthorizationService;
    }

    // Core APIs
    @GetMapping("/account/{accountId}")
    public List<Transaction> getByAccount(
            @PathVariable String accountId
            , Authentication authentication
    ) {
        resourceAuthorizationService.requireAccountAccess(authentication, accountService.getAccountByReference(accountId));
        return transactionService.getTransactionsByAccountId(accountId);
    }

    // Advanced APIs
    @GetMapping("/filter")
    public Page<Transaction> filter(
            @RequestParam String accountId,
            @RequestParam TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            Authentication authentication
    ) {
        resourceAuthorizationService.requireAccountAccess(authentication, accountService.getAccountByReference(accountId));
        return transactionService.filterTransactions(
                accountId, type, page, size, sortBy
        );
    }

    @GetMapping("/analytics/{accountId}")
    public TransactionAnalyticsDto analytics(
            @PathVariable String accountId
            , Authentication authentication
    ) {
        resourceAuthorizationService.requireAccountAccess(authentication, accountService.getAccountByReference(accountId));
        return transactionService.getAnalytics(accountId);
    }
}