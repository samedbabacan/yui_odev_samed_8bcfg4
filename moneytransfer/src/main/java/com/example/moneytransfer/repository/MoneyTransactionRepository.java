package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.MoneyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.example.moneytransfer.entity.TransactionStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface MoneyTransactionRepository
        extends JpaRepository<MoneyTransaction, Long>,
        JpaSpecificationExecutor<MoneyTransaction> {
    @Query("select sum(t.amount) from MoneyTransaction t " +
            "where t.toAccount.id = :accountId and t.status = :status " +
            "and t.createdAt >= :start and t.createdAt < :end")
    BigDecimal sumIncoming(@Param("accountId") Long accountId,
                           @Param("status") TransactionStatus status,
                           @Param("start") Instant start, @Param("end") Instant end);

    @Query("select sum(t.amount) from MoneyTransaction t " +
            "where t.fromAccount.id = :accountId and t.status = :status " +
            "and t.createdAt >= :start and t.createdAt < :end")
    BigDecimal sumOutgoing(@Param("accountId") Long accountId,
                           @Param("status") TransactionStatus status,
                           @Param("start") Instant start, @Param("end") Instant end);

    @Query("select count(t) from MoneyTransaction t " +
            "where (t.fromAccount.id = :accountId or t.toAccount.id = :accountId) " +
            "and t.status = :status and t.createdAt >= :start and t.createdAt < :end")
    long countForAccount(@Param("accountId") Long accountId,
                         @Param("status") TransactionStatus status,
                         @Param("start") Instant start, @Param("end") Instant end);

    List<MoneyTransaction> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(Instant start, Instant end);

}