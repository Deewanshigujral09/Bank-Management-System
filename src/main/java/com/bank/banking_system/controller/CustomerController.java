
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.Customer;
import com.bank.banking_system.service.CustomerService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Create customer
    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        return customerService.createCustomer(customer);
    }

    // Admin creates customer with login credentials
    @PostMapping("/with-login")
    public ResponseEntity<Customer> createCustomerWithLogin(
            @RequestBody CustomerRegistrationRequest request) {

        Customer customer = customerService.createCustomerWithLogin(
                request.customer(),
                request.username(),
                request.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    // Get all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    // Update customer
    @PutMapping("/{id}")
    public Customer updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer customer) {
        return customerService.updateCustomer(id, customer);
    }

    public record CustomerRegistrationRequest(
            Customer customer,
            String username,
            String password
    ) {}
}
