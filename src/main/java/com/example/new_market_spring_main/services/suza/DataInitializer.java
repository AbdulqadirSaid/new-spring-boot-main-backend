package com.example.new_market_spring_main.services.suza;

import com.example.new_market_spring_main.models.Admin;
import com.example.new_market_spring_main.models.Role;
import com.example.new_market_spring_main.models.User;
import com.example.new_market_spring_main.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository) {
        return args -> {
            String adminEmail = "admin@example.com";

            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                Admin admin = new Admin();
                admin.setFullName("System Admin");
                admin.setEmail(adminEmail);
                admin.setPassword("admin123");
                admin.setPhone("0000000000");
                admin.setAddress("System HQ");
                admin.setRole(Role.ADMIN);

                userRepository.save(admin);

                userRepository.save(admin);
                System.out.println("✅ Default admin created: " + adminEmail);
            } else {
                System.out.println("ℹ️ Admin already exists.");
            }
        };
    }
}
