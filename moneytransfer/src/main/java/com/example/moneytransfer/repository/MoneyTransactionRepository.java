package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.MoneyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MoneyTransactionRepository extends JpaRepository<MoneyTransaction, Long> {

    Page<MoneyTransaction> findByFromAccountIdOrToAccountId(Long fromId, Long toId, Pageable pageable);
}
