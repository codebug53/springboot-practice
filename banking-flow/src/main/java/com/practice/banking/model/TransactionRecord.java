package com.practice.banking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transaction_records")
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32)
    private String fromAccountNumber;

    @Column(length = 32)
    private String toAccountNumber;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferStatus status;

    @Column(length = 255)
    private String referenceNote;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    protected TransactionRecord() {
    }

    public TransactionRecord(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount,
            TransactionType type,
            TransferStatus status,
            String referenceNote) {
        this.fromAccountNumber = fromAccountNumber;
        this.toAccountNumber = toAccountNumber;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.referenceNote = referenceNote;
        this.occurredAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getFromAccountNumber() {
        return fromAccountNumber;
    }

    public String getToAccountNumber() {
        return toAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public String getReferenceNote() {
        return referenceNote;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
