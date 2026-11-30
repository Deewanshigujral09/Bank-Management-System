
package com.bank.banking_system.service;

import com.bank.banking_system.entity.Customer;
import com.bank.banking_system.repository.CustomerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Create a new customer
    public Customer createCustomer(Customer customer) {

        if (customer.getFullName() == null ||
                customer.getFullName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer name is required"
            );
        }

        if (customer.getEmail() == null ||
                customer.getEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email is required"
            );
        }

        if (customer.getPhone() == null ||
                customer.getPhone().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Phone number is required"
            );
        }

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists"
            );
        }

        if (customerRepository.existsByPhone(customer.getPhone())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Phone number already exists"
            );
        }

        return customerRepository.save(customer);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get customer by ID
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));
    }

    // Update customer details
    public Customer updateCustomer(Long id, Customer updatedCustomer) {

        Customer existingCustomer = getCustomerById(id);

        if (updatedCustomer.getFullName() == null ||
                updatedCustomer.getFullName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer name is required"
            );
        }

        if (updatedCustomer.getEmail() == null ||
                updatedCustomer.getEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email is required"
            );
        }

        if (updatedCustomer.getPhone() == null ||
                updatedCustomer.getPhone().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Phone number is required"
            );
        }

        customerRepository.findByEmail(updatedCustomer.getEmail())
                .filter(customer -> !customer.getId().equals(id))
                .ifPresent(customer -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists"
                    );
                });

        customerRepository.findByPhone(updatedCustomer.getPhone())
                .filter(customer -> !customer.getId().equals(id))
                .ifPresent(customer -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Phone number already exists"
                    );
                });

        existingCustomer.setFullName(updatedCustomer.getFullName());
        existingCustomer.setEmail(updatedCustomer.getEmail());
        existingCustomer.setPhone(updatedCustomer.getPhone());
        existingCustomer.setAddress(updatedCustomer.getAddress());

        return customerRepository.save(existingCustomer);
    }
}
