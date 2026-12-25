package com.nikhil.redisdemo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nikhil.redisdemo.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{

}
