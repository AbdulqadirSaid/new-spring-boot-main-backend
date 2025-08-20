package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.MarketOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MarketOwnerRepository extends JpaRepository<MarketOwner, Long> {
    Optional<MarketOwner> findByEmail(String email);

}
