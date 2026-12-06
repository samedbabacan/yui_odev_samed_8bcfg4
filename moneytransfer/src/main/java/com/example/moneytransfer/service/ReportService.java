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
import com.example.moneytransfer.dto.PeriodReportRow;
import com.example.moneytransfer.dto.ReportPeriod;
import com.example.moneytransfer.entity.MoneyTransaction;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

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
    private static class PeriodStats {
        long total = 0;
        long success = 0;
        long failed = 0;
        BigDecimal volume = BigDecimal.ZERO;
    }

    public List<PeriodReportRow> periodReport(ReportPeriod period,
                                              LocalDate startDate, LocalDate endDate) {
        ZoneId zone = ZoneId.of("Europe/Istanbul");
        Instant start = startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(zone).toInstant();

        List<MoneyTransaction> transactions = moneyTransactionRepository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end);

        Map<LocalDate, PeriodStats> groups = new TreeMap<>();

        for (MoneyTransaction t : transactions) {
            LocalDate day = t.getCreatedAt().atZone(zone).toLocalDate();

            LocalDate key;
            if (period == ReportPeriod.DAILY) {
                key = day;
            } else if (period == ReportPeriod.WEEKLY) {
                key = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            } else {
                key = day.withDayOfMonth(1);
            }

            PeriodStats stats = groups.get(key);
            if (stats == null) {
                stats = new PeriodStats();
                groups.put(key, stats);
            }

            stats.total++;
            if (t.getStatus() == TransactionStatus.SUCCESS) {
                stats.success++;
                stats.volume = stats.volume.add(t.getAmount());
            } else if (t.getStatus() == TransactionStatus.FAILED) {
                stats.failed++;
            }
        }

        List<PeriodReportRow> rows = new ArrayList<>();
        for (Map.Entry<LocalDate, PeriodStats> entry : groups.entrySet()) {
            PeriodStats s = entry.getValue();
            rows.add(new PeriodReportRow(entry.getKey(), s.total, s.success, s.failed, s.volume));
        }
        return rows;
    }
}
