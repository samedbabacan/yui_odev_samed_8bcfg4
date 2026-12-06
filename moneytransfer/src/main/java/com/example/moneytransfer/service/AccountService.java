package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.entity.Customer;
import com.example.moneytransfer.repository.AccountRepository;
import com.example.moneytransfer.repository.CustomerRepository;
import com.example.moneytransfer.repository.MoneyTransactionRepository;
import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.entity.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import com.example.moneytransfer.exception.NotFoundException;
@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final MoneyTransactionRepository transactionRepository;
    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository, MoneyTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }
    public Account create(Long customerId, BigDecimal initialBalance){
        if (initialBalance == null || initialBalance.signum() < 0){
            throw new IllegalArgumentException("Bakiye boş veya negatif olamaz.");
        }
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new NotFoundException("Müşteri bulunamadı."));
        return accountRepository.save(new Account(customer, initialBalance));
    }
    public java.util.List<Account> list() {
        return accountRepository.findAll();
    }
    @Transactional
    public Account setActive(Long accountId, boolean active) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Hesap bulunamadı"));
        if (active) {
            account.activate();
        } else {
            account.deactivate();
        }
        return account;
    }
    @Transactional
    public Account deposit(Long accountId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Tutar 0'dan büyük olmalı.");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Hesap bulunamadı."));
        account.deposit(amount);

        MoneyTransaction record = new MoneyTransaction(
                TransactionType.DEPOSIT, null, account, amount);
        record.markSuccess();
        transactionRepository.save(record);
        return account;
    }
    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Tutar 0'dan büyük olmalı");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Hesap bulunamadı."));
        account.withdraw(amount);

        MoneyTransaction record = new MoneyTransaction(
                TransactionType.WITHDRAW, account, null, amount);
        record.markSuccess();
        transactionRepository.save(record);
        return account;
    }
    public Account get(Long accountId) {
        return accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Hesap bulunamadı."));
    }
}
