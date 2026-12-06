package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.entity.TransactionType;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class FailedTransactionService {

    private final AccountRepository accountRepository;
    private final MoneyTransactionRepository moneyTransactionRepository;

    public FailedTransactionService(AccountRepository accountRepository, MoneyTransactionRepository moneyTransactionRepository) {
        this.accountRepository = accountRepository;
        this.moneyTransactionRepository = moneyTransactionRepository;
    }
    @Transactional
    public void recordFailedTransfer(Long fromId, Long toId, BigDecimal amount, String reason) {
        if (amount == null ||amount.signum() <= 0) {
            return;
        }
        Account fromAccount = accountRepository.findById(fromId).orElse(null);
        Account toAccount = accountRepository.findById(toId).orElse(null);

        MoneyTransaction record = new MoneyTransaction(TransactionType.TRANSFER, fromAccount, toAccount, amount);
        record.markFailed(reason);
        moneyTransactionRepository.save(record);
    }
    @Transactional
    public void recordFailedSingle(TransactionType type, Long accountId,
                                   BigDecimal amount, String reason) {
        if (amount == null || amount.signum() <= 0) {
            return;
        }
        Account account = accountRepository.findById(accountId).orElse(null);
        if (account == null) {
            return;
        }
        Account from = null;
        Account to = null;

        if (type == TransactionType.WITHDRAW) {
            from = account;
        } else if (type == TransactionType.DEPOSIT) {
            to = account;
        }

        MoneyTransaction record = new MoneyTransaction(type, from, to, amount);
        record.markFailed(reason);
        moneyTransactionRepository.save(record);
    }
}
