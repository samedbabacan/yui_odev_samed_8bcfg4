package com.example.moneytransfer.entity;

import jakarta.persistence.*;
@Entity

public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    protected  Customer() {
    }
    public Customer(String name) {
        this.name = name;
    }
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    public void changeName(String name){
        this.name = name;
    }
}
