package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.MoneyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MoneyTransactionRepository
        extends JpaRepository<MoneyTransaction, Long>,
        JpaSpecificationExecutor<MoneyTransaction> {
}