package com.practice.banking.repository;

import com.practice.banking.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    List<TransactionRecord> findByFromAccountNumberOrToAccountNumberOrderByOccurredAtDesc(
            String fromAccountNumber,
            String toAccountNumber
    );
}
