package com.practice.banking.service;

import com.practice.banking.dto.AccountResponse;
import com.practice.banking.dto.CreateAccountRequest;
import com.practice.banking.exception.AccountNotFoundException;
import com.practice.banking.exception.InsufficientFundsException;
import com.practice.banking.model.Account;
import com.practice.banking.model.TransactionRecord;
import com.practice.banking.model.TransactionType;
import com.practice.banking.model.TransferStatus;
import com.practice.banking.repository.AccountRepository;
import com.practice.banking.repository.TransactionRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRecordRepository transactionRecordRepository) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists: " + request.getAccountNumber());
        }
        Account account = new Account(
                request.getAccountNumber(),
                request.getOwnerName(),
                request.getInitialBalance()
        );
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional
    public AccountResponse deposit(String accountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        transactionRecordRepository.save(new TransactionRecord(
                null,
                accountNumber,
                amount,
                TransactionType.DEPOSIT,
                TransferStatus.COMPLETED,
                "Cash deposit"
        ));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse withdraw(String accountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(accountNumber);
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        transactionRecordRepository.save(new TransactionRecord(
                accountNumber,
                null,
                amount,
                TransactionType.WITHDRAWAL,
                TransferStatus.COMPLETED,
                "Cash withdrawal"
        ));
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<TransactionRecord> getAccountHistory(String accountNumber) {
        if (!accountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountNotFoundException(accountNumber);
        }
        return transactionRecordRepository
                .findByFromAccountNumberOrToAccountNumberOrderByOccurredAtDesc(accountNumber, accountNumber);
    }
}
