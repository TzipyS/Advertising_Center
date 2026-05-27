package com.example.demo.Controllers;

import com.example.demo.Models.Customer;
import com.example.demo.Services.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@Validated
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/register")
    public ResponseEntity<Customer> register(@Valid @RequestBody Customer customer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.registerCustomer(customer.getEmail(), customer.getPassword()));
    }

    @PostMapping("/login")
    public ResponseEntity<Customer> login(@Valid @RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.loginCustomer(customer.getEmail(), customer.getPassword()));
    }
}
