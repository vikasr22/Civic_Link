package com.locationbased.corporatecomplaint;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
public class CrimeMappingApplication {

	public static void main(String[] args) {
		SpringApplication.run(CrimeMappingApplication.class, args);
		log.info("Pathhole app running.....");
	}

}
