package com.bankingsystem.service;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.model.Account;
import com.bankingsystem.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.TransactionType;
import com.bankingsystem.repository.TransactionRepository;
import org.springframework.security.core.Authentication;
import com.bankingsystem.security.ResourceAuthorizationService;
import com.bankingsystem.util.Money;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private ResourceAuthorizationService resourceAuthorizationService;
    @Autowired
    private EntityManager entityManager;

    public Account createAccount(Account account) {
        account.setBalance(BigDecimal.ZERO);
        return accountRepository.save(account);
    }

    public Optional<Account> getFirstAccountByUserId(String userId) {
        return accountRepository.findFirstByUserIdOrderByIdAsc(Long.valueOf(userId));
    }
    public BigDecimal getBalance(String accountId) {
        return getAccountById(accountId).getBalance();
    }

    @Transactional
    public Account deposit(String accountId, BigDecimal amount) {
        Money.requireValidAmount(amount);
        Account account = lock(getAccountByReference(accountId));
        ensureNotFrozen(account);
        account.setBalance(Money.orZero(account.getBalance()).add(amount));
        saveTransaction(account.getId(), amount, TransactionType.CREDIT);
        return accountRepository.save(account);
    }

    @Transactional
    public Account withdraw(String accountId, BigDecimal amount) {
        Money.requireValidAmount(amount);
        Account account = lock(getAccountByReference(accountId));
        ensureNotFrozen(account);
        requireFunds(account, amount);
        account.setBalance(account.getBalance().subtract(amount));
        saveTransaction(account.getId(), amount, TransactionType.DEBIT);
        return accountRepository.save(account);
    }

    @Cacheable(value = "accounts", key = "#accountId")
    public Account getAccountById(String accountId) {
        return getAccountByReference(accountId);
    }

    public Account getAccountByReference(String reference) {
        try {
            return accountRepository.findById(Long.valueOf(reference))
                    .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        } catch (NumberFormatException exception) {
            return accountRepository.findByAccountNumber(reference)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        }
    }

    @Transactional
    public void transfer(String fromReference, String toReference, BigDecimal amount, Authentication authentication) {
        Money.requireValidAmount(amount);
        Account from = getAccountByReference(fromReference);
        resourceAuthorizationService.requireAccountAccess(authentication, from);
        Account to = getAccountByReference(toReference);
        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        // Always lock the lower ID first, so opposite transfers cannot deadlock.
        if (from.getId() < to.getId()) {
            lock(from);
            lock(to);
        } else {
            lock(to);
            lock(from);
        }
        ensureNotFrozen(from);
        ensureNotFrozen(to);
        requireFunds(from, amount);
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(Money.orZero(to.getBalance()).add(amount));
        accountRepository.save(from);
        accountRepository.save(to);
        saveTransaction(from.getId(), amount, TransactionType.DEBIT);
        saveTransaction(to.getId(), amount, TransactionType.CREDIT);
    }

    /** Locks the row until the transaction ends and reloads it, so the balance is the latest committed one. */
    private Account lock(Account account) {
        entityManager.refresh(account, LockModeType.PESSIMISTIC_WRITE);
        return account;
    }

    private void requireFunds(Account account, BigDecimal amount) {
        if (Money.orZero(account.getBalance()).compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
    }

    private void saveTransaction(Long accountId, BigDecimal amount, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    @CacheEvict(value = "accounts", key = "#account.id")
    public Account save(Account account) {
        return accountRepository.save(account);
    }

    private void ensureNotFrozen(Account account) {
        if (account.isFrozen()) {
            throw new IllegalStateException("Account is frozen");
        }
    }
}
