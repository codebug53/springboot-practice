package com.practice.banking.config;

import com.practice.banking.model.Account;
import com.practice.banking.model.TransactionRecord;
import com.practice.banking.model.TransactionType;
import com.practice.banking.model.TransferStatus;
import com.practice.banking.repository.AccountRepository;
import com.practice.banking.repository.TransactionRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    public DataSeeder(
            AccountRepository accountRepository,
            TransactionRecordRepository transactionRecordRepository) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            return;
        }

        List<Account> accounts = List.of(
                new Account("ACC-1001", "Aarav Mehta", new BigDecimal("2500.00")),
                new Account("ACC-1002", "Priya Nair", new BigDecimal("1200.00")),
                new Account("ACC-1003", "Daniel Brooks", new BigDecimal("450.00")),
                new Account("ACC-1004", "Sofia Alvarez", new BigDecimal("5000.00"))
        );
        accountRepository.saveAll(accounts);

        List<TransactionRecord> records = List.of(
                new TransactionRecord(
                        null,
                        "ACC-1001",
                        new BigDecimal("2500.00"),
                        TransactionType.DEPOSIT,
                        TransferStatus.COMPLETED,
                        "Opening deposit"
                ),
                new TransactionRecord(
                        "ACC-1004",
                        "ACC-1002",
                        new BigDecimal("300.00"),
                        TransactionType.TRANSFER,
                        TransferStatus.COMPLETED,
                        "Monthly rent share"
                ),
                new TransactionRecord(
                        "ACC-1002",
                        null,
                        new BigDecimal("100.00"),
                        TransactionType.WITHDRAWAL,
                        TransferStatus.COMPLETED,
                        "ATM withdrawal"
                )
        );
        transactionRecordRepository.saveAll(records);
    }
}
