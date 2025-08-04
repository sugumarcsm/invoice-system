package com.payilagam.invoicesystem.controller;

import com.payilagam.invoicesystem.dto.EnrollmentDTO;
import com.payilagam.invoicesystem.response.ApiResponse;
import com.payilagam.invoicesystem.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing enrollments between students and courses.
 */
@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = "*") // Allow requests from any frontend
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @Autowired
    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    /**
     * Create a new enrollment using EnrollmentDTO.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentDTO>> createEnrollment(@Valid @RequestBody EnrollmentDTO enrollmentDto) {
        EnrollmentDTO savedDto = enrollmentService.createEnrollment(enrollmentDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Enrollment successful", savedDto));
    }

    /**
     * Retrieve all enrollments.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EnrollmentDTO>>> getAllEnrollments() {
        List<EnrollmentDTO> enrollments = enrollmentService.getAllEnrollments();
        return ResponseEntity.ok(new ApiResponse<>(200, "List of all enrollments", enrollments));
    }

    /**
     * Get enrollment by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentDTO>> getEnrollmentById(@PathVariable Long id) {
        EnrollmentDTO dto = enrollmentService.getEnrollmentById(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Enrollment found", dto));
    }

    /**
     * Update an existing enrollment.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentDTO>> updateEnrollment(@PathVariable Long id,
                                                                       @Valid @RequestBody EnrollmentDTO dto) {
        EnrollmentDTO updated = enrollmentService.updateEnrollment(id, dto);
        return ResponseEntity.ok(new ApiResponse<>(200, "Enrollment updated successfully", updated));
    }

    /**
     * Delete an enrollment by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Enrollment deleted successfully", null));
    }
}