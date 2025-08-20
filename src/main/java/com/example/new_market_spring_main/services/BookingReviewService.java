package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.BookingReview;
import com.example.new_market_spring_main.repositories.BookingReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookingReviewService {

    private final BookingReviewRepository bookingReviewRepository;

    public BookingReviewService(BookingReviewRepository bookingReviewRepository) {
        this.bookingReviewRepository = bookingReviewRepository;
    }

    public BookingReview createReview(BookingReview review) {
        return bookingReviewRepository.save(review);
    }

    public List<BookingReview> getAllReviews() {
        return bookingReviewRepository.findAll();
    }

    public BookingReview getReviewById(Long id) {
        return bookingReviewRepository.findById(id).orElse(null);
    }

    public BookingReview updateReview(Long id, BookingReview details) {
        BookingReview review = bookingReviewRepository.findById(id).orElseThrow();
        review.setRating(details.getRating());
        review.setComment(details.getComment());
        review.setBooking(details.getBooking());
        return bookingReviewRepository.save(review);
    }

    public void deleteReview(Long id) {
        bookingReviewRepository.deleteById(id);
    }
}
