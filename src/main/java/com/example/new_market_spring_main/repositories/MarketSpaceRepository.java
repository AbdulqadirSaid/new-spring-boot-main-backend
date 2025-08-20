package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.MarketSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface MarketSpaceRepository extends JpaRepository<MarketSpace, Long> {
    List<MarketSpace> findByFloor_Market_Id(Long marketId);
    List<MarketSpace> findByFloor_Id(Long floorId);
}
