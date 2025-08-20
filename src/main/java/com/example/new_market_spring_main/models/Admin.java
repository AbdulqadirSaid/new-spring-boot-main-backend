package com.example.new_market_spring_main.models;

import com.example.new_market_spring_main.models.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Data;

@Entity
@DiscriminatorValue("ADMIN")
@Data
public class Admin extends User {
    // No extra fields needed unless you want specific admin properties
}
