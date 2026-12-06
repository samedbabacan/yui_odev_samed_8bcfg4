package com.example.moneytransfer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PeriodReportRow(
        LocalDate periodStart,
        long totalCount,
        long successCount,
        long failedCount,
        BigDecimal successVolume) { }