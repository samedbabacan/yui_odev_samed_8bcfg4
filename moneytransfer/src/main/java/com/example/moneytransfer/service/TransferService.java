package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.entity.TransactionType;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import com.example.moneytransfer.exception.NotFoundException;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final MoneyTransactionRepository moneyTransactionRepository;

    public TransferService(AccountRepository accountRepository,
                           MoneyTransactionRepository moneyTransactionRepository) {
        this.accountRepository = accountRepository;
        this.moneyTransactionRepository = moneyTransactionRepository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Tutar 0'dan büyük olmalı");
        }
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Aynı hesaba transfer yapılamaz");
        }

        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Account first = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new NotFoundException("Hesap bulunamadı"));
        Account second = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new NotFoundException("Hesap bulunamadı"));

        Account from;
        Account to;
        if (fromId.equals(firstId)) {
            from = first;
            to = second;
        } else {
            from = second;
            to = first;
        }

        from.withdraw(amount);
        to.deposit(amount);

        MoneyTransaction record = new MoneyTransaction(
                TransactionType.TRANSFER, from, to, amount);
        record.markSuccess();
        moneyTransactionRepository.save(record);
    }
}