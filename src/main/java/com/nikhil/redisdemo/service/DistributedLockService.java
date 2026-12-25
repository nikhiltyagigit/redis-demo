package com.nikhil.redisdemo.service;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class DistributedLockService {

	private final RedisTemplate<String, String> redisTemplate;

	// Redis LAU Script for Distributed System
	private static final DefaultRedisScript<Long> RELEASE_LOCK = new DefaultRedisScript<Long>("""
			if redis.call('GET',KEYS[1])==ARGV[1] then
				return redis.call('DEL',KEYS[1])
			else
				return 0
			end
			""", Long.class);

	public DistributedLockService(@Qualifier("redisTemplateV2") RedisTemplate<String, String> redisTemplate) {
		super();
		this.redisTemplate = redisTemplate;
	}

	public String acquireLock(String key) {

		String lockValue = UUID.randomUUID().toString();

		boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, lockValue, 10, TimeUnit.SECONDS);

		if (acquired) {
			return lockValue;
		}

		return null;
	}

	public void releaseLock(String key, String lockValue) {

		redisTemplate.execute(RELEASE_LOCK, Collections.singletonList(key), lockValue);

	}

}
