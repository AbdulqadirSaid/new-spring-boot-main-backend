package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.BookingReview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingReviewRepository extends JpaRepository<BookingReview, Long> {
}
