package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Client UI Application - Web interface for triggering OTA updates and viewing workflows.
 * Runs on port 8080.
 */
@SpringBootApplication
public class ClientUiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClientUiApplication.class, args);
	}

}
