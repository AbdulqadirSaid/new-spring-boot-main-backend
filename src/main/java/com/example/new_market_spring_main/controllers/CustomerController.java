package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.Customer;
import com.example.new_market_spring_main.models.Role;
import com.example.new_market_spring_main.services.CustomerService;
import com.example.new_market_spring_main.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private UserService userService;

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(userService.getAllCustomers());
    }

    @PostMapping("/add")
    public ResponseEntity<String> addCustomer(@RequestBody Customer customer) {
        customer.setRole(Role.CUSTOMER);
        userService.saveUser(customer);
        return ResponseEntity.ok("Customer created");
    }

    @PutMapping(value = "/update/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<String> updateCustomer(
            @PathVariable Long id,
            @RequestPart("customer") Customer updatedCustomer,
            @RequestPart(value = "images", required = false) MultipartFile imageFile
    ) throws IOException { // Added throws IOException
        String result = customerService.updateCustomer(id, updatedCustomer, imageFile);

        if (result.equals("Customer not found.")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
        return userService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        boolean deleted = customerService.deleteCustomer(id);
        if (deleted) {
            return ResponseEntity.ok("Customer deleted successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found.");
        }
    }
}