package com.salvatore.tracker_spese;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ! Punto di partenza dell'applicazione: avvia Spring Boot

@SpringBootApplication
public class TrackerSpeseApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrackerSpeseApplication.class, args);
	}

}

// ? http://localhost:8080/ FRONTEND

// ! http://localhost:8080/api/categorie JSON

// * http://localhost:8080/api/spese JSON