package com.nikhil.redisdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.nikhil.redisdemo.entity.User;

import tools.jackson.databind.ObjectMapper;

@Configuration
public class RedisConfig {

	@Bean
	public RedisTemplate<String, User> redisTemplate(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, User> template = new RedisTemplate<String, User>();

		template.setConnectionFactory(connectionFactory);
		template.setKeySerializer(new StringRedisSerializer());

		ObjectMapper objectMapper = new ObjectMapper();
		JacksonJsonRedisSerializer<User> genericJacksonJsonRedisSerializer = new JacksonJsonRedisSerializer<>(
				objectMapper, User.class);
		template.setValueSerializer(genericJacksonJsonRedisSerializer);
		template.afterPropertiesSet();

		return template;
	}

	
	//for distributed Redis Lock
	@Bean
	public RedisTemplate<String, String> redisTemplateV2(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
		redisTemplate.setConnectionFactory(connectionFactory);
		redisTemplate.setValueSerializer(new StringRedisSerializer());
		redisTemplate.setKeySerializer(new StringRedisSerializer());

		redisTemplate.afterPropertiesSet();

		return redisTemplate;
	}

	@Bean
	public String configureRedis(RedisConnectionFactory connectionFactory) {

		RedisConnection connection = connectionFactory.getConnection();

		connection.setConfig("maxmemory", "80mb");
		connection.setConfig("maxmemory-policy", "allkeys-lfu");

		return "Redis Config updated";
	}
	
	
	
	

}
