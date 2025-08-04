package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.dto.EnrollmentDTO;
import com.payilagam.invoicesystem.exception.ResourceNotFoundException;
import com.payilagam.invoicesystem.mapper.EnrollmentMapper;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Enrollment;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.CourseRepository;
import com.payilagam.invoicesystem.repository.EnrollmentRepository;
import com.payilagam.invoicesystem.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing student enrollments into courses.
 */
@Service
@Transactional
public class EnrollmentService {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentService.class);

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    /**
     * Create a new enrollment using Student ID and Course ID.
     */
    public EnrollmentDTO createEnrollment(EnrollmentDTO dto) {
        logger.info("Creating enrollment for studentId={}, courseId={}", dto.getStudentId(), dto.getCourseId());

        // Step 1: Validate student
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        // Step 2: Validate course
        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + dto.getCourseId()));

        // Step 3: Prevent duplicate enrollment
        enrollmentRepository.findByStudentIdAndCourseId(dto.getStudentId(), dto.getCourseId())
                .ifPresent(e -> {
                    throw new RuntimeException("Student already enrolled in this course.");
                });

        // Step 4: Create new Enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setStatus(dto.getStatus());
        enrollment.setDeleted(false);
        enrollment.setCreatedAt(LocalDateTime.now());
        enrollment.setCreatedBy("System"); // or from context

        // Step 5: Save and return DTO
        Enrollment saved = enrollmentRepository.save(enrollment);
        logger.info("Enrollment created with ID: {}", saved.getId());

        return EnrollmentMapper.toDto(saved); // ✅ FIXED
    }

    /**
     * Get all enrollments.
     */
    public List<EnrollmentDTO> getAllEnrollments() {
        logger.info("Fetching all enrollments");
        return enrollmentRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a single enrollment by its ID.
     */
    public EnrollmentDTO getEnrollmentById(Long id) {
        logger.info("Fetching enrollment with ID: {}", id);
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + id));
        return toDTO(enrollment);
    }

    /**
     * Update an existing enrollment.
     */
    public EnrollmentDTO updateEnrollment(Long id, EnrollmentDTO dto) {
        logger.info("Updating enrollment with ID: {}", id);
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with ID: " + id));

        // Only update mutable fields
        enrollment.setEnrollmentDate(dto.getEnrolledAt());
        enrollment.setStatus(dto.getStatus());

        Enrollment updated = enrollmentRepository.save(enrollment);
        return toDTO(updated);
    }

    /**
     * Delete an enrollment by ID.
     */
    public void deleteEnrollment(Long id) {
        logger.info("Deleting enrollment with ID: {}", id);
        if (!enrollmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Enrollment not found with ID: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    // ------------------ Helper Methods ------------------

    /**
     * Convert Enrollment entity to EnrollmentDTO.
     */
    private EnrollmentDTO toDTO(Enrollment enrollment) {
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudent().getId());
        dto.setCourseId(enrollment.getCourse().getId());
        dto.setEnrolledAt(enrollment.getEnrollmentDate());
        dto.setStatus(enrollment.getStatus());
        dto.setCreatedAt(enrollment.getCreatedAt());
        dto.setUpdatedAt(enrollment.getUpdatedAt());
        return dto;
    }
}