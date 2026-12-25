package com.nikhil.redisdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.nikhil.redisdemo.entity.Student;
import com.nikhil.redisdemo.service.StudentService;

@RestController
public class StudentController {

	private StudentService studentService;

	public StudentController(StudentService studentService) {
		super();
		this.studentService = studentService;
	}

	@GetMapping("/student/{id}")
	public Student getStudent(@PathVariable Long id) {
		return studentService.getStudent(id);
	}

	@PostMapping("/student")
	public String createUser(@RequestBody Student student) {

		return studentService.createStudent(student);
	}

	@GetMapping("/student/{id}/{course}")
	public Student getStudentByIdAndCourse(@PathVariable Long id, @PathVariable String course) {

		return studentService.getStudentByIdAndCourse(id, course);
	}
}
