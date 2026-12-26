package com.bankingsystem.service;

import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.AccountType;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import com.bankingsystem.security.ResourceAuthorizationService;
import com.bankingsystem.model.TransactionType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private Authentication authentication;
    @Mock private EntityManager entityManager;
    @Spy private ResourceAuthorizationService resourceAuthorizationService = new ResourceAuthorizationService();
    @InjectMocks private AccountService accountService;
    private Account account;

    @BeforeEach
    void setUp() {
        lenient().when(authentication.isAuthenticated()).thenReturn(true);
        account = new Account();
        account.setId(1L);
        account.setUserId(10L);
        account.setAccountNumber("account-uuid");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(money("100.0"));
    }

    @Test
    void createAccountStartsWithZeroBalance() {
        when(accountRepository.save(account)).thenReturn(account);

        Account result = accountService.createAccount(account);

        assertSame(account, result);
        assertMoney("0.0", result.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void depositUpdatesBalanceByNumericId() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        Account result = accountService.deposit("1", money("25.0"));

        assertMoney("125.0", result.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void depositResolvesUuidAccountNumber() {
        when(accountRepository.findByAccountNumber("account-uuid")).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        accountService.deposit("account-uuid", money("25.0"));

        assertMoney("125.0", account.getBalance());
        verify(accountRepository).findByAccountNumber("account-uuid");
    }

    @Test
    void withdrawRejectsInsufficientBalance() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw("1", money("101.0")));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void frozenAccountCannotDeposit() {
        account.setFrozen(true);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class, () -> accountService.deposit("1", money("10.0")));
    }

    @Test
    void transferDebitsAndCreditsBothAccounts() {
        Account recipient = new Account();
        recipient.setId(2L);
        recipient.setUserId(20L);
        recipient.setBalance(money("50.0"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.findByAccountNumber("recipient-uuid")).thenReturn(Optional.of(recipient));
        when(authentication.getName()).thenReturn("10");

        accountService.transfer("1", "recipient-uuid", money("40.0"), authentication);

        assertMoney("60.0", account.getBalance());
        assertMoney("90.0", recipient.getBalance());
        verify(accountRepository).save(account);
        verify(accountRepository).save(recipient);
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void transferRejectsSourceOwnedByAnotherUser() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(authentication.getName()).thenReturn("99");

        assertThrows(AccessDeniedException.class,
                () -> accountService.transfer("1", "2", money("10.0"), authentication));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void depositRecordsACreditTransaction() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        accountService.deposit("1", money("25.50"));

        verify(transactionRepository).save(argThat(transaction ->
                transaction.getAccountId().equals(1L)
                        && transaction.getAmount().compareTo(money("25.50")) == 0
                        && transaction.getTransactionType() == TransactionType.CREDIT
                        && transaction.getTransactionDate() != null));
    }

    @Test
    void withdrawCanEmptyTheAccountAndRecordsADebit() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        accountService.withdraw("1", money("100.00"));

        assertMoney("0", account.getBalance());
        verify(transactionRepository).save(argThat(transaction ->
                transaction.getTransactionType() == TransactionType.DEBIT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "0.001", "10.555", "1000000000000000"})
    void invalidAmountsAreRejected(String amount) {
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit("1", money(amount)));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw("1", money(amount)));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer("1", "2", money(amount), authentication));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transferLocksTheLowerIdFirst() {
        account.setId(9L);
        Account recipient = new Account();
        recipient.setId(2L);
        when(accountRepository.findById(9L)).thenReturn(Optional.of(account));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(recipient));
        when(authentication.getName()).thenReturn("10");

        accountService.transfer("9", "2", money("10.00"), authentication);

        InOrder order = inOrder(entityManager);
        order.verify(entityManager).refresh(recipient, LockModeType.PESSIMISTIC_WRITE);
        order.verify(entityManager).refresh(account, LockModeType.PESSIMISTIC_WRITE);
        assertMoney("10", recipient.getBalance());
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), () -> "expected " + expected + " but was " + actual);
    }
}
