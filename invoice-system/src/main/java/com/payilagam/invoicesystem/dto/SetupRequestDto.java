package com.payilagam.invoicesystem.dto;

import com.payilagam.invoicesystem.model.Student;

public class SetupRequestDto {
    private CourseDto courseDto;
    private Student student;
	public CourseDto getCourseDto() {
		return courseDto;
	}
	public void setCourseDto(CourseDto courseDto) {
		this.courseDto = courseDto;
	}
	public Student getStudent() {
		return student;
	}
	public void setStudent(Student student) {
		this.student = student;
	}

    // Getters & setters
}