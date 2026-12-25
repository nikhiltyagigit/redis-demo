package com.nikhil.redisdemo.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.nikhil.redisdemo.entity.User;
import com.nikhil.redisdemo.service.UserService;

@RestController
public class UserController {

	private final RedisTemplate<String, User> redisTemplate;
	private final UserService service;

	public UserController(RedisTemplate<String, User> redisTemplate, UserService service) {
		super();
		this.redisTemplate = redisTemplate;
		this.service = service;
	}

	@GetMapping("/redis-test")
	public User redisTest() {
		String key = "user:test";
		User user = new User("Nikhil", "old@email.com");

		redisTemplate.opsForValue().set(key, user);

		return redisTemplate.opsForValue().get(key);
	}

	@GetMapping("/users/{id}")
	public User getUser(@PathVariable Long id) {
		return service.getUser(id);
	}

	@PostMapping("/user")
	public User createUser(@RequestBody User user) {
		return service.createUser(user);
	}

	@PutMapping("/user/{id}")
	public User updateUser(@PathVariable Long id, @RequestBody User user) {

		return service.updateUser(id, user);

	}
	
	@DeleteMapping("/user/{id}")
	public String removeUser(@PathVariable Long id) {
		return service.removeUser(id);
	}

}
