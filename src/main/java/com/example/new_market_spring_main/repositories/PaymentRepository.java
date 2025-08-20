package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByControlNumber(String controlNumber);
}

