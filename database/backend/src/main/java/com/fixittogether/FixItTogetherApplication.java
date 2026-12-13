package com.fixittogether;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the whole backend.
@SpringBootApplication
public class FixItTogetherApplication {

    public static void main(String[] args) {
        // Starts the web server and connects to the database
        SpringApplication.run(FixItTogetherApplication.class, args);
    }
}
