package com.example.moneytransfer.dto;

import java.math.BigDecimal;

public record AccountReportResponse(
        Long accountId,
        BigDecimal totalIn,
        BigDecimal totalOut,
        BigDecimal net,
        long successCount,
        long failedCount) { }
