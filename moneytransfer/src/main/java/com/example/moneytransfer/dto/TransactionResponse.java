package com.example.moneytransfer.dto;

import com.example.moneytransfer.entity.*;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id, String referenceNo,
        TransactionType type, TransactionStatus status,
        Long fromAccountId, Long toAccountId,
        BigDecimal amount, String failureReason, Instant createdAt) {

    public static TransactionResponse from(MoneyTransaction t) {
        return new TransactionResponse(
                t.getId(), t.getReferenceNo(), t.getType(), t.getStatus(),
                t.getFromAccount() == null ? null : t.getFromAccount().getId(),
                t.getToAccount() == null ? null : t.getToAccount().getId(),
                t.getAmount(), t.getFailureReason(), t.getCreatedAt());
    }
}