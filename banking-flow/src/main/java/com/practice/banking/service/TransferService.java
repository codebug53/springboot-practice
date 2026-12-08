package com.practice.banking.service;

import com.practice.banking.dto.TransferRequest;
import com.practice.banking.dto.TransferResponse;
import com.practice.banking.exception.AccountNotFoundException;
import com.practice.banking.exception.InsufficientFundsException;
import com.practice.banking.exception.TransferNegativeFundsException;
import com.practice.banking.model.Account;
import com.practice.banking.model.TransactionRecord;
import com.practice.banking.model.TransactionType;
import com.practice.banking.model.TransferStatus;
import com.practice.banking.repository.AccountRepository;
import com.practice.banking.repository.TransactionRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    public TransferService(
            AccountRepository accountRepository,
            TransactionRecordRepository transactionRecordRepository) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Transactional
    public synchronized TransferResponse transfer(TransferRequest request)  {
        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(request.getFromAccountNumber()));

        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(request.getToAccountNumber()));

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(request.getFromAccountNumber());
        }

        if(request.getAmount().compareTo(BigDecimal.ZERO) <= 0){
            throw new TransferNegativeFundsException(request.getAmount());
        }
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        TransactionRecord record = transactionRecordRepository.save(new TransactionRecord(
                fromAccount.getAccountNumber(),
                toAccount.getAccountNumber(),
                request.getAmount(),
                TransactionType.TRANSFER,
                TransferStatus.COMPLETED,
                request.getReferenceNote()
        ));

        return TransferResponse.completed(
                record.getId(),
                record.getFromAccountNumber(),
                record.getToAccountNumber(),
                record.getAmount(),
                "Transfer completed",
                record.getOccurredAt()
        );
    }
}
