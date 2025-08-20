package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Floor;
import com.example.new_market_spring_main.models.Market;
import com.example.new_market_spring_main.models.MarketSpace;
import com.example.new_market_spring_main.repositories.FloorRepository;
import com.example.new_market_spring_main.repositories.MarketRepository;
import com.example.new_market_spring_main.repositories.MarketSpaceRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class MarketSpaceService {

    private final MarketSpaceRepository marketSpaceRepository;
    private final MarketRepository marketRepository;
    private final FloorRepository floorRepository;

    public MarketSpaceService(MarketSpaceRepository marketSpaceRepository,
                              MarketRepository marketRepository,
                              FloorRepository floorRepository) {
        this.marketSpaceRepository = marketSpaceRepository;
        this.marketRepository = marketRepository;
        this.floorRepository = floorRepository;
    }

    public MarketSpace createMarketSpaceWithImage(
            String type,
            double price,
            String title,
            int totalSpaces,
            Long floorId,
            byte[] imageBytes
    ) throws IOException {
        Floor floor = null;
        if (floorId != null) {
            floor = floorRepository.findById(floorId)
                    .orElseThrow(() -> new IOException("Floor not found with ID: " + floorId));
        }
        MarketSpace ms = new MarketSpace();
        ms.setType(type);
        ms.setPrice(price);
        ms.setTitle(title);
        ms.setTotalSpaces(totalSpaces);
        ms.setImage(imageBytes);
        ms.setFloor(floor);
        return marketSpaceRepository.save(ms);
    }

    // This is the new service method for updating with multipart form data
    public MarketSpace updateMarketSpaceWithImage(
            Long id,
            String title,
            int totalSpaces,
            String type,
            double price,
            byte[] imageBytes
    ) {
        Optional<MarketSpace> existingOpt = marketSpaceRepository.findById(id);
        if (existingOpt.isPresent()) {
            MarketSpace existing = existingOpt.get();
            existing.setTitle(title);
            existing.setType(type);
            existing.setPrice(price);
            existing.setTotalSpaces(totalSpaces);
            // Only update the image if a new one was provided
            if (imageBytes != null) {
                existing.setImage(imageBytes);
            }
            // Note: The floor cannot be changed with this method, you may need a separate one if that's a requirement
            return marketSpaceRepository.save(existing);
        }
        return null;
    }

    // This is the old service method that is no longer used by the controller
    public MarketSpace updateMarketSpace(Long id, MarketSpace updatedSpace) {
        Optional<MarketSpace> existingOpt = marketSpaceRepository.findById(id);
        if (existingOpt.isPresent()) {
            MarketSpace existing = existingOpt.get();
            existing.setTitle(updatedSpace.getTitle());
            existing.setType(updatedSpace.getType());
            existing.setPrice(updatedSpace.getPrice());
            existing.setImage(updatedSpace.getImage());
            existing.setTotalSpaces(updatedSpace.getTotalSpaces());
            existing.setFloor(updatedSpace.getFloor());
            return marketSpaceRepository.save(existing);
        }
        return null;
    }

    // The rest of your existing methods remain the same
    public List<MarketSpace> getAllMarketSpaces() {
        return marketSpaceRepository.findAll();
    }

    public MarketSpace getMarketSpaceById(Long id) {
        return marketSpaceRepository.findById(id).orElse(null);
    }

    public void deleteMarketSpace(Long id) {
        marketSpaceRepository.deleteById(id);
    }

    public List<MarketSpace> getMarketSpacesByMarketId(Long marketId) {
        return marketSpaceRepository.findByFloor_Market_Id(marketId);
    }

    public List<MarketSpace> getMarketSpacesByFloorId(Long floorId) {
        return marketSpaceRepository.findByFloor_Id(floorId);
    }
}