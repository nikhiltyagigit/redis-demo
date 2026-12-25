package com.nikhil.redisdemo.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nikhil.redisdemo.entity.User;
import com.nikhil.redisdemo.exception.UserNotFoundException;
import com.nikhil.redisdemo.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository repository;
	private final RedisTemplate<String, User> redisTemplate;
	private final RedisTemplate<String, String> redisTemplateV2;
	private final DistributedLockService distributedLockService;

	public UserService(UserRepository repository, RedisTemplate<String, User> redisTemplate,
			RedisTemplate<String, String> redisTemplateV2, DistributedLockService distributedLockService) {
		super();
		this.repository = repository;
		this.redisTemplate = redisTemplate;
		this.distributedLockService = distributedLockService;
		this.redisTemplateV2 = redisTemplateV2;
	}

	// lock entire method
	public synchronized User getUserV1(Long id) {
		String key = "user:" + id;
		User cachedUser = redisTemplate.opsForValue().get(key);
		if (cachedUser != null) {
			System.out.println("User found in cache");
			return cachedUser;
		}
		System.out.println("Cache missed");
		User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException("User Not Found"));
		redisTemplate.opsForValue().set(key, user, 1, TimeUnit.MINUTES);
		return user;
	}

	// lock a block but then other have to wait even if they want some other value
	public User getUserV2(Long id) {
		String key = "user:" + id;
		User cachedUser = redisTemplate.opsForValue().get(key);
		if (cachedUser != null) {
			System.out.println("User found in cache");
			return cachedUser;
		}
		System.out.println("Cache missed");
		synchronized (UserService.class) {
			cachedUser = redisTemplate.opsForValue().get(key);
			if (cachedUser != null) {
				System.out.println("User found in cache");
				return cachedUser;
			}
			User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException("User Not Found"));
			redisTemplate.opsForValue().set(key, user, 1, TimeUnit.MINUTES);
			return user;
		}
	}

	private final ConcurrentHashMap<Long, Object> locks = new ConcurrentHashMap<Long, Object>();

	// will lock per user id and if two comes to get different user, both will enter
	// the block
	public User getUserV3(Long id) {
		String key = "user:" + id;
		User cachedUser = redisTemplate.opsForValue().get(key);
		if (cachedUser != null) {
			System.out.println("User found in cache");
			return cachedUser;
		}
		System.out.println("Cache missed");

		Object lock = locks.computeIfAbsent(id, k -> new Object());
		synchronized (lock) {
			cachedUser = redisTemplate.opsForValue().get(key);
			if (cachedUser != null) {
				System.out.println("User found in cache");
				return cachedUser;
			}
			User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException("User Not Found"));
			redisTemplate.opsForValue().set(key, user, 1, TimeUnit.MINUTES);
			return user;
		}
	}

	// for distributed redis
	public User getUser(Long id) {

		String cacheKey = "user:" + id;
		String lockKey = "lock:user:" + id;

		// 1. Check cache
		User cachedUser = redisTemplate.opsForValue().get(cacheKey);

		if (cachedUser != null) {
			System.out.println("User found in cache");
			return cachedUser;
		}

		System.out.println("Cache missed");

		// 2. Try to acquire distributed lock
		String lockValue = distributedLockService.acquireLock(lockKey);

		if (lockValue != null) {
			try {
				System.out.println("Lock acquired");

				// 3. IMPORTANT: Recheck cache
				cachedUser = redisTemplate.opsForValue().get(cacheKey);

				if (cachedUser != null) {
					System.out.println("Another instance already populated cache");
					return cachedUser;
				}

				// 4. Query DB
				User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException("User Not Found"));

				// 5. Populate cache
				redisTemplate.opsForValue().set(cacheKey, user, 1, TimeUnit.MINUTES);

				return user;

			} catch (Exception e) {
				// TODO: handle exception
			} finally {
				distributedLockService.releaseLock(lockKey, lockValue);
			}
		}
		// 6. Lock acquisition failed
		System.out.println("Could not acquire lock");

		return null;
	}

	public User createUser(User user) {

		User newUser = repository.save(user);

		return newUser;
	}

	public String removeUser(Long id) {
		User deletedUser = getUser(id);
		String key = "user:" + id;

		repository.deleteById(id);
		redisTemplate.delete(key);
		return deletedUser.getName() + " removed successfully";
	}

	@Transactional
	public User updateUser(Long id, User user) {

		User existingUser = repository.findById(id).orElseThrow(() -> new RuntimeException("User Not Found"));

		existingUser.setName(user.getName());
		existingUser.setEmail(user.getEmail());

		User savedUser = repository.save(existingUser);

		String key = "user:" + id;
		redisTemplate.delete(key);

		return savedUser;

	}

}
