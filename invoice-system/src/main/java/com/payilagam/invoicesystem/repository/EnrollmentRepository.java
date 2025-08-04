package com.payilagam.invoicesystem.repository;

import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Enrollment;
import com.payilagam.invoicesystem.model.Student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Enrollment entity.
 * Extends JpaRepository to provide CRUD operations and JPA features.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /**
     * Find an enrollment by student ID and course ID.
     * Useful to check if a student is already enrolled in a course.
     * 
     * @param studentId the ID of the student
     * @param courseId the ID of the course
     * @return Optional containing the Enrollment if found, else empty
     */
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByStudentIdAndCourseId(Student student, Course course);

	boolean existsByStudentAndCourse(Student savedStudent, Course course);

}