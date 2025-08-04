package com.payilagam.invoicesystem.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.payilagam.invoicesystem.model.EnrollmentStatus;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * DTO for transferring Enrollment data between client and server.
 *
 * <p>This class ensures:
 * - Input validation
 * - Clean API contracts
 * - Data abstraction (hides internal entity logic)
 * - Easier maintenance and testing
 */
@JsonInclude(Include.NON_NULL)
public class EnrollmentDTO {

    /** Auto-generated enrollment ID (used only in responses). */
    private Long id;

    /** Student's ID. Mandatory for creating a new enrollment. */
    @NotNull(message = "Student ID is required")
    private Long studentId;

    /** Course's ID. Mandatory for creating a new enrollment. */
    @NotNull(message = "Course ID is required")
    private Long courseId;

    /** Date and time of enrollment. Mandatory for creation. */
   // @NotNull(message = "Enrollment date is required")
    private LocalDateTime enrolledAt;

    /** Enrollment status: ACTIVE, COMPLETED, CANCELLED. */
    @NotNull(message = "Status is required")
    private EnrollmentStatus status;

    /** Auto-filled when enrollment is created. */
    private LocalDateTime createdAt;

    /** Auto-filled when enrollment is updated. */
    private LocalDateTime updatedAt;

    // ======================
    // Constructors
    // ======================

    public EnrollmentDTO() {}

    public EnrollmentDTO(Long id, Long studentId, Long courseId,
                         LocalDateTime enrolledAt, EnrollmentStatus status,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrolledAt = enrolledAt;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ======================
    // Getters and Setters
    // ======================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(LocalDateTime enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ======================
    // toString
    // ======================

    @Override
    public String toString() {
        return "EnrollmentDTO{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", courseId=" + courseId +
                ", enrolledAt=" + enrolledAt +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}