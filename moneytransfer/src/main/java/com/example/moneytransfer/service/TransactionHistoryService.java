package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TransactionHistoryService {
    private final MoneyTransactionRepository moneyTransactionRepository;
    public TransactionHistoryService(MoneyTransactionRepository moneyTransactionRepository) {
        this.moneyTransactionRepository = moneyTransactionRepository;
    }
    public Page<MoneyTransaction> history(Long accountId, Pageable pageable) {
        return moneyTransactionRepository.findByFromAccountIdOrToAccountId(accountId,accountId,pageable);

    }
}
