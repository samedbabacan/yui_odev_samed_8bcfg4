package com.example.moneytransfer.service;

import com.example.moneytransfer.dto.AccountReportResponse;
import com.example.moneytransfer.entity.TransactionStatus;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Service
public class ReportService {
    private final MoneyTransactionRepository moneyTransactionRepository;
    public ReportService(MoneyTransactionRepository moneyTransactionRepository) {
        this.moneyTransactionRepository = moneyTransactionRepository;
    }

    public AccountReportResponse accountReport(Long accountId, LocalDate startDate, LocalDate endDate){
        ZoneId zone = ZoneId.of("Europe/Istanbul");
        Instant start = (startDate == null)
                ? Instant.EPOCH
                : startDate.atStartOfDay(zone).toInstant();
        Instant end = (endDate == null)
                ? Instant.now().plus(1, ChronoUnit.DAYS)
                : endDate.plusDays(1).atStartOfDay(zone).toInstant();

        BigDecimal totalIn = moneyTransactionRepository.sumIncoming(accountId, TransactionStatus.SUCCESS, start, end);
        BigDecimal totalOut = moneyTransactionRepository.sumOutgoing(accountId, TransactionStatus.SUCCESS, start, end);

        if (totalIn == null) {
            totalIn = BigDecimal.ZERO;
        }
        if (totalOut == null) {
            totalOut = BigDecimal.ZERO;
        }

        long success = moneyTransactionRepository.countForAccount(accountId, TransactionStatus.SUCCESS, start, end);
        long failed = moneyTransactionRepository.countForAccount(accountId, TransactionStatus.FAILED, start, end);

        return new AccountReportResponse(accountId, totalIn, totalOut, totalIn.subtract(totalOut), success, failed);
    }

}
