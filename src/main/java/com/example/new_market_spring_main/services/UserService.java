package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Customer;
import com.example.new_market_spring_main.models.Role;
import com.example.new_market_spring_main.models.User;
import com.example.new_market_spring_main.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Create or update any user
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get a specific user
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // Delete a user
    public String deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return "User deleted successfully.";
        }
        return "User not found.";
    }

    // Get customers only
    public List<Customer> getAllCustomers() {
        return userRepository.findByRole(Role.CUSTOMER)
                .stream()
                .map(user -> (Customer) user)
                .toList();
    }

    // Get user by email (for login)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Get specific customer
    public Optional<Customer> getCustomerById(Long id) {
        return userRepository.findById(id)
                .filter(user -> user.getRole() == Role.CUSTOMER)
                .map(user -> (Customer) user);
    }
}
