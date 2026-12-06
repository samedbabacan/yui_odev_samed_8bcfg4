package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.entity.Customer;
import com.example.moneytransfer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.moneytransfer.exception.NotFoundException;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Müşteri ismi boş olamaz.");
        }

        Customer customer = new Customer(name);
        return customerRepository.save(customer);
    }

    public java.util.List<Customer> list() {
        return customerRepository.findAll();
    }

    @Transactional
    public Customer update(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Müşteri ismi boş olamaz");
        }
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new NotFoundException("Müşteri bulunamadı."));
        customer.changeName(name);
        return customer;

    }
}

