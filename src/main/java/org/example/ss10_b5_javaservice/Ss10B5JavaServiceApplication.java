package org.example.ss10_b5_javaservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"org.example.ss10_b5_javaservice", "com.rikkeistore"})
@EnableAspectJAutoProxy
@EnableJpaRepositories(basePackages = "com.rikkeistore.repository")
@EntityScan(basePackages = "com.rikkeistore.model.entity")
public class Ss10B5JavaServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(Ss10B5JavaServiceApplication.class, args);
	}

}
