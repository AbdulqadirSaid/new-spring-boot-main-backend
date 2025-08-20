package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.BookingReview;
import com.example.new_market_spring_main.services.BookingReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class BookingReviewController {

    private final BookingReviewService bookingReviewService;

    public BookingReviewController(BookingReviewService bookingReviewService) {
        this.bookingReviewService = bookingReviewService;
    }

    @PostMapping
    public ResponseEntity<BookingReview> create(@RequestBody BookingReview review) {
        return ResponseEntity.ok(bookingReviewService.createReview(review));
    }

    @GetMapping
    public ResponseEntity<List<BookingReview>> getAll() {
        return ResponseEntity.ok(bookingReviewService.getAllReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingReview> getById(@PathVariable Long id) {
        BookingReview review = bookingReviewService.getReviewById(id);
        if (review == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(review);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingReview> update(@PathVariable Long id, @RequestBody BookingReview details) {
        return ResponseEntity.ok(bookingReviewService.updateReview(id, details));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookingReviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
