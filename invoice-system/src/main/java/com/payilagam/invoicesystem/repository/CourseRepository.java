package com.payilagam.invoicesystem.repository;

import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Used to check duplicate title (case-insensitive)
    Optional<Course> findByTitleIgnoreCase(String title);

    Optional<Course> findByCourseName(String courseName);
    
    
    
    // Used for searching courses by title (partial match)
    List<Course> findByTitleContainingIgnoreCase(String title);
}

	