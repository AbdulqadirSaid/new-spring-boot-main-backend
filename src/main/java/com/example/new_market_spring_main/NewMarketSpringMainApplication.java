package com.example.new_market_spring_main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling

public class NewMarketSpringMainApplication {

	public static void main(String[] args) {
		SpringApplication.run(NewMarketSpringMainApplication.class, args);
	}

}

