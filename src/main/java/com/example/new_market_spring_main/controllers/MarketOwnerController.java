package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.MarketOwner;
import com.example.new_market_spring_main.services.MarketOwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/market-owners")
@CrossOrigin(origins = "http://localhost:3000")
public class MarketOwnerController {

    private final MarketOwnerService marketOwnerService;

    @Autowired
    public MarketOwnerController(MarketOwnerService marketOwnerService) {
        this.marketOwnerService = marketOwnerService;
    }

    @PostMapping("/register-market-owner")
    public ResponseEntity<String> registerMarketOwner(@RequestBody MarketOwner owner) {
        try {
            String result = marketOwnerService.registerMarketOwner(owner);
            // ✅ Return 201 CREATED for a successful registration
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            // ✅ Return 400 BAD REQUEST for a failed registration (e.g., duplicate email)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMarketOwner(@PathVariable Long id) {
        try {
            MarketOwner owner = marketOwnerService.getMarketOwnerById(id);
            return ResponseEntity.ok(owner);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<MarketOwner>> getAllMarketOwners() {
        return ResponseEntity.ok(marketOwnerService.getAllMarketOwners());
    }

    // ... (other methods are unchanged) ...
    // Note: It is highly recommended to also use ResponseEntity for other endpoints
    // to provide more specific status codes like 200, 204, 404, etc.

    @PutMapping("/{id}")
    public ResponseEntity<String> updateMarketOwner(
            @PathVariable Long id,
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String address,
            @RequestParam String email,
            @RequestParam(required = false) String password
    ) {
        boolean updated = marketOwnerService.updateMarketOwner(id, fullName, phone, address, email, password);
        if (updated) {
            return ResponseEntity.ok("Market Owner updated successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Market Owner not found");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMarketOwner(@PathVariable Long id) {
        boolean deleted = marketOwnerService.deleteMarketOwner(id);
        if (deleted) {
            return ResponseEntity.ok("Market Owner deleted successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Market Owner not found");
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        boolean statusUpdated = marketOwnerService.updateStatus(id, status);
        if (statusUpdated) {
            return ResponseEntity.ok("Status updated successfully to " + status);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Market Owner not found");
        }
    }

    @GetMapping("/by-email/{email:.+}")
    public ResponseEntity<?> getMarketOwnerByEmail(@PathVariable String email) {
        Optional<MarketOwner> ownerOpt = marketOwnerService.getMarketOwnerByEmail(email);
        if (ownerOpt.isPresent()) {
            return ResponseEntity.ok(ownerOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Market Owner not found");
        }
    }
}