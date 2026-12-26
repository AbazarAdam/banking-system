package com.bankingsystem.controller;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.AccountType;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Checks the JSON the web and mobile clients depend on: amounts stay plain numbers. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountMoneyIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private AccountRepository accountRepository;
    private Long accountId;
    private String token;

    @BeforeEach
    void setUp() {
        Account account = new Account();
        account.setUserId(77L);
        account.setAccountNumber(UUID.randomUUID().toString());
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(BigDecimal.ZERO);
        accountId = accountRepository.save(account).getId();
        token = "Bearer " + jwtUtil.generateToken("77", "USER");
    }

    @Test
    void depositsAndWithdrawalsAreExactAndRecordedOnce() throws Exception {
        send("deposit", "0.1").andExpect(status().isOk());
        send("deposit", "0.2").andExpect(status().isOk());
        send("withdraw", "0.05").andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/" + accountId + "/balance").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0.25));
        mockMvc.perform(get("/transactions/analytics/" + accountId).header("Authorization", token))
                .andExpect(jsonPath("$.totalTransactions").value(3))
                .andExpect(jsonPath("$.totalCredit").value(0.3))
                .andExpect(jsonPath("$.totalDebit").value(0.05));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.001", "null", "\"abc\""})
    void invalidAmountsReturnBadRequest(String amount) throws Exception {
        send("deposit", amount).andExpect(status().isBadRequest());
    }

    private ResultActions send(String action, String amount) throws Exception {
        return mockMvc.perform(post("/api/accounts/" + accountId + "/" + action)
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"accountId\":\"" + accountId + "\",\"amount\":" + amount + "}"));
    }
}
