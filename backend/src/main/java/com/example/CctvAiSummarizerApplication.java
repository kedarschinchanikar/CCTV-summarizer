package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class CctvAiSummarizerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CctvAiSummarizerApplication.class, args);
	}

}
