package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.MarketSpace;
import com.example.new_market_spring_main.services.MarketSpaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/market-spaces")
public class MarketSpaceController {

    private final MarketSpaceService marketSpaceService;

    public MarketSpaceController(MarketSpaceService marketSpaceService) {
        this.marketSpaceService = marketSpaceService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> createMarketSpace(
            @RequestParam String type,
            @RequestParam double price,
            @RequestParam String title,
            @RequestParam int totalSpaces,
            @RequestParam(required = false) Long floorId,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) {
        try {
            byte[] imageBytes = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                imageBytes = imageFile.getBytes();
            }
            MarketSpace saved = marketSpaceService.createMarketSpaceWithImage(
                    type, price, title, totalSpaces, floorId, imageBytes);
            return ResponseEntity.ok(saved);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // This is the new, corrected PUT endpoint
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMarketSpace(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam int totalSpaces,
            @RequestParam String type,
            @RequestParam double price,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) {
        try {
            byte[] imageBytes = null;
            if (imageFile != null && !imageFile.isEmpty()) {
                imageBytes = imageFile.getBytes();
            }
            MarketSpace updated = marketSpaceService.updateMarketSpaceWithImage(
                    id, title, totalSpaces, type, price, imageBytes);

            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Error updating space: " + e.getMessage());
        }
    }


    // The rest of your existing methods remain the same
    @GetMapping
    public ResponseEntity<List<MarketSpace>> getAllMarketSpaces() {
        return ResponseEntity.ok(marketSpaceService.getAllMarketSpaces());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MarketSpace> getMarketSpaceById(@PathVariable Long id) {
        MarketSpace space = marketSpaceService.getMarketSpaceById(id);
        if (space == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(space);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMarketSpace(@PathVariable Long id) {
        marketSpaceService.deleteMarketSpace(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-market/{marketId}")
    public ResponseEntity<List<MarketSpace>> getMarketSpacesByMarket(@PathVariable Long marketId) {
        return ResponseEntity.ok(marketSpaceService.getMarketSpacesByMarketId(marketId));
    }

    @GetMapping("/by-floor/{floorId}")
    public ResponseEntity<List<MarketSpace>> getMarketSpacesByFloor(@PathVariable Long floorId) {
        return ResponseEntity.ok(marketSpaceService.getMarketSpacesByFloorId(floorId));
    }
}