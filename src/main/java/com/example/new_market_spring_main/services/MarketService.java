package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Market;
import com.example.new_market_spring_main.repositories.MarketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MarketService {

    private final MarketRepository marketRepository;

    public MarketService(MarketRepository marketRepository) {
        this.marketRepository = marketRepository;
    }

    public List<Market> getAllMarkets() {
        return marketRepository.findAll();
    }

    public Market getMarketById(Long id) {
        Optional<Market> market = marketRepository.findById(id);
        return market.orElse(null);
    }

    public Market createMarket(Market market) {
        return marketRepository.save(market);
    }

    public Market updateMarket(Long id, Market updatedMarket) {
        Optional<Market> existingMarketOpt = marketRepository.findById(id);
        if (existingMarketOpt.isPresent()) {
            Market existingMarket = existingMarketOpt.get();
            existingMarket.setName(updatedMarket.getName());
            existingMarket.setLocation(updatedMarket.getLocation());
            existingMarket.setStatus(updatedMarket.getStatus());
            existingMarket.setImage(updatedMarket.getImage());
            // No owner field anymore

            return marketRepository.save(existingMarket);
        }
        return null;
    }

    public void deleteMarket(Long id) {
        if (!marketRepository.existsById(id)) {
            throw new IllegalArgumentException("Market with id " + id + " not found");
        }
        marketRepository.deleteById(id);
    }

    public long getProductCountByMarketName(String jumbi) {
        return 0;
    }
}
