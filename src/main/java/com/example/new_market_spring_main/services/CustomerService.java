package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Customer;
import com.example.new_market_spring_main.repositories.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public String updateCustomer(Long id, Customer updatedCustomer, MultipartFile imageFile) throws IOException {
        return customerRepository.findById(id).map(customer -> {
            customer.setFullName(updatedCustomer.getFullName());
            customer.setEmail(updatedCustomer.getEmail());
            customer.setPhone(updatedCustomer.getPhone());
            customer.setAddress(updatedCustomer.getAddress());
            // Add image handling logic here
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    customer.setImages(imageFile.getBytes());
                } catch (IOException e) {
                    throw new RuntimeException("Failed to save image", e);
                }
            }
            customerRepository.save(customer);
            return "Customer updated successfully.";
        }).orElse("Customer not found.");
    }

    public boolean deleteCustomer(Long id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public long countAllCustomers() {
        return 0;
    }
}