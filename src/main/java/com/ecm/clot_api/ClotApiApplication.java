package com.ecm.clot_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ClotApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClotApiApplication.class, args);
	}

}
