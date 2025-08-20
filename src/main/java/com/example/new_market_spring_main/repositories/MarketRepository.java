package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.Market;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketRepository extends JpaRepository<Market, Long> {
    // Hakuna methods maalum kwa sasa
}
