package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import com.example.moneytransfer.entity.TransactionType;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.time.*;
import java.util.*;
import com.example.moneytransfer.exception.NotFoundException;

@Service
public class TransactionHistoryService {
    private final MoneyTransactionRepository moneyTransactionRepository;
    public TransactionHistoryService(MoneyTransactionRepository moneyTransactionRepository) {
        this.moneyTransactionRepository = moneyTransactionRepository;
    }
    public Page<MoneyTransaction> history(Long accountId, TransactionType type,
                                          LocalDate startDate, LocalDate endDate,
                                          BigDecimal minAmount, BigDecimal maxAmount,
                                          Pageable pageable) {

        Specification<MoneyTransaction> filter = (root, query, cb) -> {
            List<Predicate> rules = new ArrayList<>();      // koşul listesi

            rules.add(cb.or(                                // her zaman: bu hesap
                    cb.equal(root.get("fromAccount").get("id"), accountId),
                    cb.equal(root.get("toAccount").get("id"), accountId)));

            if (type != null) {                             // tür
                rules.add(cb.equal(root.get("type"), type));
            }
            if (startDate != null) {                        // başlangıç tarihi
                Instant start = startDate.atStartOfDay(ZoneId.of("Europe/Istanbul")).toInstant();
                rules.add(cb.greaterThanOrEqualTo(root.<Instant>get("createdAt"), start));
            }
            if (endDate != null) {                          // bitiş tarihi (o gün dahil)
                Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.of("Europe/Istanbul")).toInstant();
                rules.add(cb.lessThan(root.<Instant>get("createdAt"), end));
            }
            if (minAmount != null) {                        // en az tutar
                rules.add(cb.greaterThanOrEqualTo(root.<BigDecimal>get("amount"), minAmount));
            }
            if (maxAmount != null) {
                rules.add(cb.lessThanOrEqualTo(root.<BigDecimal>get("amount"), maxAmount));
            }

            return cb.and(rules.toArray(new Predicate[0])); // hepsi birlikte sağlansın
        };

        return moneyTransactionRepository.findAll(filter, pageable);
    }
    public MoneyTransaction get(Long transactionId) {
        return moneyTransactionRepository.findById(transactionId).orElseThrow(() -> new NotFoundException("İşlem bulunamadı"));
    }
}
