package com.example.demo.Services;

import com.example.demo.Models.Customer;
import com.example.demo.Repositories.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Customer registerCustomer(String email, String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        if (customerRepository.existsById(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer already exists");
        }
        String hashedPassword = passwordEncoder.encode(rawPassword);
        return customerRepository.save(new Customer(normalizedEmail, hashedPassword));
    }

    public Customer loginCustomer(String email, String rawPassword) {
        Customer customer = requireCustomerByEmail(email);
        if (!passwordEncoder.matches(rawPassword, customer.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return customer;
    }

    public Customer requireCustomerByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return customerRepository.findById(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found for email: " + normalizedEmail
                ));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
