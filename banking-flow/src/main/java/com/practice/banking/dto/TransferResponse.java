package com.practice.banking.dto;

import com.practice.banking.model.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long transactionId,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        TransferStatus status,
        String message,
        Instant occurredAt
) {
    public static TransferResponse completed(
            Long transactionId,
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount,
            String message,
            Instant occurredAt) {
        return new TransferResponse(
                transactionId,
                fromAccountNumber,
                toAccountNumber,
                amount,
                TransferStatus.COMPLETED,
                message,
                occurredAt
        );
    }

    public static TransferResponse failed(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount,
            String reason) {
        return new TransferResponse(
                null,
                fromAccountNumber,
                toAccountNumber,
                amount,
                TransferStatus.FAILED,
                reason,
                Instant.now()
        );
    }
}
