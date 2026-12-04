package com.example.moneytransfer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity

public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Customer customer;

    private BigDecimal balance;
    private boolean active = true;
    protected Account() { }
    public Account(Customer customer, BigDecimal balance) {
        this.customer = customer;
        this.balance = balance;
    }
    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }
    public BigDecimal getBalance() {
        return balance;
    }
    public void withdraw(BigDecimal amount) {
        if (!active) {
            throw new IllegalArgumentException("Pasif hesaptan para çekilemez");
        }
        if (balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Yetersiz bakiye");
        }
        balance = balance.subtract(amount);
    }
    public void deposit(BigDecimal amount) {
        if (!active) {
            throw new IllegalArgumentException("Pasif hesaba para yatırılamaz");
        }
        balance = balance.add(amount);
    }
    public boolean isActive() { return active; }

    public void activate() { active = true; }

    public void deactivate() { active = false; }
}
