package com.example.new_market_spring_main.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "market_spaces")
@Data
public class MarketSpace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String type;
    private double price;

    // Total capacity of this MarketSpace (e.g., total slots)
    private int totalSpaces;

    @Lob
    @Column(length = 1000000)
    private byte[] image;

    // Indicates if any spaces are available (true = yes)
    private boolean available = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "floor_id")
    @JsonIgnoreProperties({"marketSpaces"})
    private Floor floor;

    @OneToMany(mappedBy = "marketSpace", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("marketSpace")
    private List<Booking> bookings;

    // Calculate available spaces dynamically
    public int getAvailableSpaces() {
        int bookedSpaces = bookings != null ? bookings.stream().mapToInt(Booking::getQuantity).sum() : 0;
        return totalSpaces - bookedSpaces;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getTotalSpaces() {
        return totalSpaces;
    }

    public void setTotalSpaces(int totalSpaces) {
        this.totalSpaces = totalSpaces;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Floor getFloor() {
        return floor;
    }

    public void setFloor(Floor floor) {
        this.floor = floor;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public Object getName() {
        return null;
    }
}
