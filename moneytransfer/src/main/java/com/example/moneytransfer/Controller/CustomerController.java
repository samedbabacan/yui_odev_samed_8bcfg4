package com.example.moneytransfer.Controller;

import com.example.moneytransfer.service.CustomerService;
import com.example.moneytransfer.entity.Customer;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")

public class CustomerController {

    private final CustomerService customerService;
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    record CreateCustomerRequest(String name){}

    @PostMapping
    public Customer create(@RequestBody CreateCustomerRequest request){
        return customerService.create(request.name());
    }
    @GetMapping
    public java.util.List<Customer> list(){
        return customerService.list();
    }
    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @RequestBody CreateCustomerRequest request){
        return customerService.update(id,request.name());
    }
}
