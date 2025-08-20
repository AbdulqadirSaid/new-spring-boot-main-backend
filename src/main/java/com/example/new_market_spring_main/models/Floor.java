package com.example.new_market_spring_main.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "floors")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Floor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "market_id")
    @JsonIgnoreProperties({"floors", "marketSpaces", "image", "owner", "hibernateLazyInitializer", "handler"})
    private Market market;

    @OneToMany(mappedBy = "floor", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"floor", "market", "hibernateLazyInitializer", "handler"})
    private List<MarketSpace> marketSpaces;

    public Floor() {}

    public Floor(String name, String description, Market market) {
        this.name = name;
        this.description = description;
        this.market = market;
    }
}
