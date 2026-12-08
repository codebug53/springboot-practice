package com.practice.banking.controller;

import com.practice.banking.dto.AccountResponse;
import com.practice.banking.dto.CreateAccountRequest;
import com.practice.banking.model.TransactionRecord;
import com.practice.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(request);
    }

    @GetMapping
    public List<AccountResponse> listAccounts() {
        return accountService.listAccounts();
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getAccount(@PathVariable String accountNumber) {
        return accountService.getAccount(accountNumber);
    }

    @PostMapping("/{accountNumber}/deposit")
    public AccountResponse deposit(
            @PathVariable String accountNumber,
            @RequestBody Map<String, BigDecimal> payload) {
        return accountService.deposit(accountNumber, payload.get("amount"));
    }

    @PostMapping("/{accountNumber}/withdraw")
    public AccountResponse withdraw(
            @PathVariable String accountNumber,
            @RequestBody Map<String, BigDecimal> payload) {
        return accountService.withdraw(accountNumber, payload.get("amount"));
    }

    @GetMapping("/{accountNumber}/transactions")
    public List<TransactionRecord> getTransactions(@PathVariable String accountNumber) {
        return accountService.getAccountHistory(accountNumber);
    }
}
