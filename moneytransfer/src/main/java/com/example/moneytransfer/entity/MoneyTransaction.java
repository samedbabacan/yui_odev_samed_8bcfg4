package com.example.moneytransfer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity

public class MoneyTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String referenceNo;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @ManyToOne
    private Account fromAccount;

    @ManyToOne
    private Account toAccount;
    private BigDecimal amount;
    private String failureReason;
    private Instant createdAt;

    protected  MoneyTransaction() {
    }
    public MoneyTransaction(TransactionType  type, Account fromAccount, Account toAccount, BigDecimal amount) {
        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.createdAt = Instant.now();
        this.referenceNo = UUID.randomUUID().toString();

    }
    public void markSuccess(){
        status = TransactionStatus.SUCCESS;
    }
    public void markFailed(String reason){
        status = TransactionStatus.FAILED;
        failureReason = reason;
    }
    public Long getId() {
        return id;
    }
    public String getReferenceNo() {
        return referenceNo;
    }
    public TransactionType getType() {
        return type;
    }
    public TransactionStatus getStatus() {
        return status;
    }
    public Account getFromAccount() {
        return fromAccount;
    }
    public Account getToAccount() {
        return toAccount;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public String getFailureReason() {
        return failureReason;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
