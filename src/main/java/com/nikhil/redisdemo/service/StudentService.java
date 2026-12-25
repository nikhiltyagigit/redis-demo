package com.nikhil.redisdemo.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.nikhil.redisdemo.entity.Student;
import com.nikhil.redisdemo.exception.UserNotFoundException;
import com.nikhil.redisdemo.repository.StudentRepository;

@Service
public class StudentService {

	private final StudentRepository studentRepository;

	public StudentService(StudentRepository studentRepository) {
		super();
		this.studentRepository = studentRepository;
	}

	@Cacheable("students")
	public Student getStudent(Long id) {
		System.out.println("Fetching student from DB");
		return studentRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("Student Not Found with id " + id));
	}

	public String createStudent(Student student) {

		Student newStudent = studentRepository.save(student);

		return "Student " + newStudent.getName() + " created successfully";
	}

	@Cacheable(value = "students", key = "#id+'-'+#course", sync = true, unless = "#result == null")
	public Student getStudentByIdAndCourse(Long id, String course) {

		System.out.println("inside getStudentByIdAndCourse");

		return studentRepository.findByIdAndCourse(id, course)
				.orElseThrow(() -> new UserNotFoundException("No Student found"));
	}

}
