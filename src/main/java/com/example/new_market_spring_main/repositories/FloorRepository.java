package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FloorRepository extends JpaRepository<Floor, Long> {
    List<Floor> findByMarketId(Long marketId);
}
