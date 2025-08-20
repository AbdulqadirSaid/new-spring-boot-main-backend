package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.Market;
import com.example.new_market_spring_main.models.MarketOwner;
import com.example.new_market_spring_main.repositories.MarketOwnerRepository;
import com.example.new_market_spring_main.services.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/markets")
public class MarketController {

    @Autowired
    private  MarketService marketService;

    @Autowired
    private MarketOwnerRepository marketOwnerRepository;

    @GetMapping
    public ResponseEntity<List<Market>> getAllMarkets() {
        return ResponseEntity.ok(marketService.getAllMarkets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Market> getMarketById(@PathVariable Long id) {
        Market market = marketService.getMarketById(id);
        if (market == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(market);
    }

    @PostMapping("/upload")
    public ResponseEntity<Market> createMarketWithImage(
            @RequestParam("name") String name,
            @RequestParam("location") String location,
            @RequestParam("status") String status,
            @RequestParam("marketOwnerId") Long marketOwnerId,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) {
        try {
            // Get owner from DB
            Optional<MarketOwner> ownerOpt = marketOwnerRepository.findById(marketOwnerId);
            if (ownerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(null); // Or use a custom error response
            }

            byte[] imageBytes = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                imageBytes = imageFile.getBytes();
            }

            // Create market & set owner
            Market market = new Market(name, location, status, imageBytes);
            market.setOwner(ownerOpt.get());

            // Save
            Market savedMarket = marketService.createMarket(market);
            return ResponseEntity.ok(savedMarket);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PutMapping("/update-with-image/{id}")
    public ResponseEntity<Market> updateMarketWithImage(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("location") String location,
            @RequestParam("status") String status,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) {
        try {
            Market existing = marketService.getMarketById(id);
            if (existing == null) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = (imageFile != null && !imageFile.isEmpty()) ? imageFile.getBytes() : null;
            existing.setName(name);
            existing.setLocation(location);
            existing.setStatus(status);
            if (imageBytes != null) {
                existing.setImage(imageBytes);
            }

            Market updatedMarket = marketService.updateMarket(id, existing);
            return ResponseEntity.ok(updatedMarket);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMarket(@PathVariable Long id) {
        try {
            marketService.deleteMarket(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting market");
        }
    }
}
