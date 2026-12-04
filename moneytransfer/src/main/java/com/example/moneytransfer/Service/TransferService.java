package com.example.moneytransfer.Service;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service

public class TransferService {

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0){
            throw new IllegalArgumentException("Tutar 0'dan büyük olmalı.");
        }
        if (fromId.equals(toId)){
            throw new IllegalArgumentException("Aynı hesaba transfer yapılamaz.");
        }

        Account from = accountRepository.findById(fromId).orElseThrow(() -> new IllegalArgumentException("Gönderen hesap bulunamadı."));
        Account to = accountRepository.findById(toId).orElseThrow(() -> new IllegalArgumentException("Alıcı hesap bulunamadı."));

        from.withdraw(amount);
        to.deposit(amount);

    }
}
