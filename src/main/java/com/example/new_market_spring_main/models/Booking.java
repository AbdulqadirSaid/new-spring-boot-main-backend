package com.example.new_market_spring_main.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"bookings", "market"})
    private MarketSpace marketSpace;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnoreProperties({"bookings"})
    private Customer customer;

    private LocalDate bookingDate;
    private double totalPrice;
    private String status;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private int quantity;

    private Integer space_number;

    public Integer getSpace_number() {
        return space_number;
    }

    public void setSpace_number(Integer space_number) {
        this.space_number = space_number;
    }

    private LocalDateTime statusUpdatedAt;

    public Booking() {
        this.bookingDate = LocalDate.now();
        this.status = "PENDING";
        this.statusUpdatedAt = LocalDateTime.now();
    }

    public boolean canBeApproved() {
        return "PENDING".equals(this.status);
    }

    public boolean canBeRejected() {
        return "PENDING".equals(this.status);
    }

    public boolean canBeCancelled() {
        return ("PENDING".equals(this.status) || "APPROVED".equals(this.status))
                && !this.startDate.isBefore(LocalDate.now());
    }

    public Object getRejectionReason() {
        return null;
    }
}
