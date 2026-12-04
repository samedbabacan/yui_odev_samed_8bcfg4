package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.MoneyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MoneyTransactionRepository extends JpaRepository<MoneyTransaction, Long> {

}
