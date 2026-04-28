package com.locationbased.corporatecomplaint.config;

import java.io.FileInputStream;
import java.io.IOException;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class FirebaseConfig {
	
	@Value("${firebase.serviceAccountKey}")
    private String serviceAccountKey;

    @Value("${firebase.databaseUrl}")
    private String databaseUrl;

	@PostConstruct
	public void initializeFirebase() {
		try {
			log.info("Initializing Firebase...");
			
			// Load the Firebase Admin SDK service account key
			FileInputStream serviceAccount = new FileInputStream(
					serviceAccountKey);

			FirebaseOptions options = FirebaseOptions.builder()
					.setCredentials(GoogleCredentials.fromStream(serviceAccount))
					.setDatabaseUrl(
							databaseUrl)
					.build();

			// Initialize the default FirebaseApp instance
			if (FirebaseApp.getApps().isEmpty()) {
				FirebaseApp.initializeApp(options);
				log.info("Firebase initialized successfully.");
			}
		} catch (IOException e) {
			log.error("Failed to initialize Firebase: {}", e.getMessage());
			throw new RuntimeException("Failed to initialize Firebase", e);
		}
	}
}