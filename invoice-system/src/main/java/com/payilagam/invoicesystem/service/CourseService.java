package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.dto.CourseDto;
import com.payilagam.invoicesystem.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseService {

    // Create a new course
    Course createCourse(Course course);

    // Get all courses
    List<Course> getAllCourses();

    // Get a course by ID
    Course getCourseById(Long id);

    // Update an existing course
    Course updateCourse(Long id, Course updatedCourse);

    // Delete a course by ID
    boolean deleteCourse(Long id);

    // Toggle the active/inactive status of a course
    Optional<Course> toggleCourseStatus(Long id);

    // Search courses by title (partial match)
    List<Course> searchCoursesByTitle(String title);

	Course createCourse(CourseDto dto);

	Course updateCourse(Long id, CourseDto dto);

	
	List<CourseDto> getAllCourseDtos();
}