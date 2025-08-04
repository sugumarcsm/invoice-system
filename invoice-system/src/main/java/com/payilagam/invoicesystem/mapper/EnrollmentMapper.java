package com.payilagam.invoicesystem.mapper;

import com.payilagam.invoicesystem.dto.EnrollmentDTO;
import com.payilagam.invoicesystem.model.Enrollment;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Mapper utility for converting between Enrollment entity and EnrollmentDTO.
 */
public class EnrollmentMapper {

    /**
     * Converts an Enrollment entity to an EnrollmentDTO.
     *
     * @param enrollment the entity to convert.
     * @return the converted DTO, or null if input is null.
     */
    public static EnrollmentDTO toDto(Enrollment enrollment) {
        if (enrollment == null) return null;

        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(enrollment.getId());
        dto.setStudentId(enrollment.getStudent() != null ? enrollment.getStudent().getId() : null);
        dto.setCourseId(enrollment.getCourse() != null ? enrollment.getCourse().getId() : null);
        dto.setEnrolledAt(enrollment.getEnrollmentDate());
        dto.setStatus(enrollment.getStatus());
        dto.setCreatedAt(enrollment.getCreatedAt());
        dto.setUpdatedAt(enrollment.getUpdatedAt());

        return dto;
    }

    /**
     * Converts an EnrollmentDTO to an Enrollment entity.
     *
     * Note: This does not set Student or Course because DTO only holds IDs.
     * Those should be set externally before saving.
     *
     * @param dto the DTO to convert.
     * @return the entity, or null if input is null.
     */
    public static Enrollment toEntity(EnrollmentDTO dto) {
        if (dto == null) return null;

        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setStatus(dto.getStatus());
        // Student and Course should be set manually using their IDs
        return enrollment;
    }
}