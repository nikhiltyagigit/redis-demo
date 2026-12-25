package com.nikhil.redisdemo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import com.nikhil.redisdemo.entity.User;
import com.nikhil.redisdemo.repository.UserRepository;

@SpringBootApplication
@EnableCaching //for spring to manage cache 
public class RedisDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(RedisDemoApplication.class, args);
	}

	@Bean
	CommandLineRunner init(UserRepository repository) {
		return args -> {
			repository.save(new User("Nikhil", "old@email.com"));
		};
	}

}
