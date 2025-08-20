package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Floor;
import com.example.new_market_spring_main.models.Market;
import com.example.new_market_spring_main.repositories.FloorRepository;
import com.example.new_market_spring_main.repositories.MarketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FloorService {

    private final FloorRepository floorRepository;
    private final MarketRepository marketRepository;

    public FloorService(FloorRepository floorRepository, MarketRepository marketRepository) {
        this.floorRepository = floorRepository;
        this.marketRepository = marketRepository;
    }

    public List<Floor> getAllFloors() {
        return floorRepository.findAll();
    }

    public Floor getFloorById(Long id) {
        return floorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Floor not found with id: " + id));
    }

    public List<Floor> getFloorsByMarketId(Long marketId) {
        return floorRepository.findByMarketId(marketId);
    }

    public Floor createFloor(Long marketId, Floor floor) {
        Market market = marketRepository.findById(marketId)
                .orElseThrow(() -> new RuntimeException("Market not found with id: " + marketId));
        floor.setMarket(market);
        return floorRepository.save(floor);
    }

    public Floor updateFloor(Long id, Floor updatedFloor) {
        Floor existing = floorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Floor not found with id: " + id));

        existing.setName(updatedFloor.getName());
        existing.setDescription(updatedFloor.getDescription());

        // If a new market is set, update it
        if (updatedFloor.getMarket() != null) {
            Long newMarketId = updatedFloor.getMarket().getId();
            if (newMarketId != null) {
                Market market = marketRepository.findById(newMarketId)
                        .orElseThrow(() -> new RuntimeException("Market not found with id: " + newMarketId));
                existing.setMarket(market);
            }
        }

        return floorRepository.save(existing);
    }

    public void deleteFloor(Long id) {
        if (!floorRepository.existsById(id)) {
            throw new RuntimeException("Floor not found with id: " + id);
        }
        floorRepository.deleteById(id);
    }
}
