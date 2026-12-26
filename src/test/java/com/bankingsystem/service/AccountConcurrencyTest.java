package com.bankingsystem.service;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.AccountType;
import com.bankingsystem.model.Role;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.User;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import com.bankingsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs real, simultaneous transactions. CI repeats this class against MySQL. */
@SpringBootTest
@ActiveProfiles("test")
class AccountConcurrencyTest {
    private static final int THREADS = 8;
    private static final int OPERATIONS = 200;

    @Autowired private AccountService accountService;
    @Autowired private AdminService adminService;
    @Autowired private AccountRepository accountRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void oppositeTransfersKeepTheTotalAndDoNotDeadlock() throws Exception {
        Account first = account("1000.00");
        Account second = account("1000.00");

        List<Exception> failures = runTogether(i -> {
            Account from = i % 2 == 0 ? first : second;
            Account to = i % 2 == 0 ? second : first;
            accountService.transfer(id(from), id(to), new BigDecimal("1.10"), owner(from));
        });

        assertEquals(List.of(), failures);
        assertMoney("1000.00", balance(first));
        assertMoney("1000.00", balance(second));
        assertEquals(OPERATIONS, transactions(first).size());
        assertEquals(OPERATIONS, transactions(second).size());
    }

    @Test
    void simultaneousDepositsAreAllCounted() throws Exception {
        Account account = account("0.00");

        List<Exception> failures = runTogether(i -> accountService.deposit(id(account), new BigDecimal("0.10")));

        assertEquals(List.of(), failures);
        assertMoney("20.00", balance(account));
        assertEquals(OPERATIONS, transactions(account).size());
    }

    @Test
    void simultaneousWithdrawalsCannotOverdraw() throws Exception {
        Account account = account("50.00");

        List<Exception> failures = runTogether(i -> accountService.withdraw(id(account), BigDecimal.ONE));

        assertEquals(OPERATIONS - 50, failures.size());
        assertMoney("0.00", balance(account));
        assertEquals(50, transactions(account).size());
    }

    @Test
    void adminChangesDoNotOverwriteDeposits() throws Exception {
        Account account = account("0.00");

        List<Exception> failures = runTogether(i -> {
            if (i % 2 == 0) {
                accountService.deposit(id(account), BigDecimal.ONE);
            } else {
                adminService.setFrozen(id(account), false);
            }
        });

        assertEquals(List.of(), failures);
        assertMoney("100.00", balance(account));
    }

    private interface Operation {
        void run(int index);
    }

    private List<Exception> runTogether(Operation operation) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        try {
            List<Callable<Exception>> tasks = new ArrayList<>();
            for (int i = 0; i < OPERATIONS; i++) {
                int index = i;
                tasks.add(() -> {
                    try {
                        operation.run(index);
                        return null;
                    } catch (Exception exception) {
                        return exception;
                    }
                });
            }
            List<Exception> failures = new ArrayList<>();
            for (Future<Exception> result : pool.invokeAll(tasks, 60, TimeUnit.SECONDS)) {
                assertTrue(!result.isCancelled(), "Timed out, possibly a deadlock");
                if (result.get() != null) {
                    failures.add(result.get());
                }
            }
            return failures;
        } finally {
            pool.shutdownNow();
        }
    }

    private Account account(String balance) {
        User user = new User();
        user.setName("Test user");
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setRole(Role.USER);
        Account account = new Account();
        account.setUserId(userRepository.save(user).getId());
        account.setAccountNumber(UUID.randomUUID().toString());
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal(balance));
        return accountRepository.save(account);
    }

    private Authentication owner(Account account) {
        return new UsernamePasswordAuthenticationToken(String.valueOf(account.getUserId()), null, List.of());
    }

    private String id(Account account) {
        return String.valueOf(account.getId());
    }

    private BigDecimal balance(Account account) {
        return accountRepository.findById(account.getId()).orElseThrow().getBalance();
    }

    private List<Transaction> transactions(Account account) {
        return transactionRepository.findByAccountId(account.getId());
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "expected " + expected + " but was " + actual);
    }
}
