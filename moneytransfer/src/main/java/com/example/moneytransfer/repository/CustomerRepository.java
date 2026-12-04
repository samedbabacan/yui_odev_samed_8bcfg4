package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}

