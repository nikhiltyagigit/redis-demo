package com.nikhil.redisdemo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nikhil.redisdemo.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

	Optional<Student> findByIdAndCourse(Long id, String course);

}
