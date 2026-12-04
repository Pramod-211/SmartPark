package com.smartpark.smartpark_project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartparkProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartparkProjectApplication.class, args);
	}

}
