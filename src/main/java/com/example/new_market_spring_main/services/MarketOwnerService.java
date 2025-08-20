package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.MarketOwner;
import com.example.new_market_spring_main.models.Role;
import com.example.new_market_spring_main.models.User;
import com.example.new_market_spring_main.repositories.MarketOwnerRepository;
import com.example.new_market_spring_main.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MarketOwnerService {

    private final MarketOwnerRepository marketOwnerRepository;
    private final UserRepository userLoginRepository;

    @Autowired
    public MarketOwnerService(MarketOwnerRepository marketOwnerRepository, UserRepository userLoginRepository) {
        this.marketOwnerRepository = marketOwnerRepository;
        this.userLoginRepository = userLoginRepository;
    }

    public String registerMarketOwner(MarketOwner owner) {
        // ✅ Check for duplicate email in the user table first.
        if (userLoginRepository.findByEmail(owner.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists!");
        }

        // ✅ If the email is unique, proceed with saving the MarketOwner.
        marketOwnerRepository.save(owner);

        // ✅ After saving the MarketOwner, create and save the corresponding User for login.
        User login = new User();
        login.setEmail(owner.getEmail());
        login.setPassword(owner.getPassword());
        login.setRole(Role.MARKET_OWNER);

        userLoginRepository.save(login);

        return "Market owner registered successfully.";
    }

    // ... other methods remain unchanged
    public MarketOwner getMarketOwnerById(Long id) {
        return marketOwnerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MarketOwner not found with ID: " + id));
    }

    public List<MarketOwner> getAllMarketOwners() {
        return marketOwnerRepository.findAll();
    }

    public boolean updateMarketOwner(Long id, String fullName, String phone, String address, String email, String password) {
        Optional<MarketOwner> optionalOwner = marketOwnerRepository.findById(id);
        if (optionalOwner.isEmpty()) {
            return false;
        }

        MarketOwner owner = optionalOwner.get();
        owner.setFullName(fullName);
        owner.setPhone(phone);
        owner.setAddress(address);
        owner.setEmail(email);
        if (password != null && !password.isEmpty()) {
            owner.setPassword(password);

            userLoginRepository.findByEmail(email).ifPresent(login -> {
                login.setPassword(password);
                userLoginRepository.save(login);
            });
        }

        marketOwnerRepository.save(owner);
        return true;
    }

    public boolean deleteMarketOwner(Long id) {
        if (!marketOwnerRepository.existsById(id)) {
            return false;
        }
        marketOwnerRepository.deleteById(id);
        return true;
    }

    public boolean updateStatus(Long id, String status) {
        Optional<MarketOwner> optionalOwner = marketOwnerRepository.findById(id);
        if (optionalOwner.isEmpty()) {
            return false;
        }
        MarketOwner owner = optionalOwner.get();
        marketOwnerRepository.save(owner);
        return true;
    }

    public Optional<MarketOwner> getMarketOwnerByEmail(String email) {
        return marketOwnerRepository.findByEmail(email);
    }
}