package com.locationbased.corporatecomplaint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class AppConfig {
	
	// BCryptPasswordEncoder Object
	@Bean
	BCryptPasswordEncoder newBCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
