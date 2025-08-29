package com.example.healthrx.submission;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class HealthSubmissionApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthSubmissionApplication.class, args);
	}
	/*
	* Name : Nikhil Prakash
	* Roll No. 22BCE0208
	* */
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
