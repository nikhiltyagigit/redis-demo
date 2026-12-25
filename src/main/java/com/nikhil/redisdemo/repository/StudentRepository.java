package com.nikhil.redisdemo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nikhil.redisdemo.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

}
