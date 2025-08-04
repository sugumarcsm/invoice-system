package com.payilagam.invoicesystem.mapper;

import com.payilagam.invoicesystem.dto.StudentDTO;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Student;

/**
 * Utility class for converting between Student entity and StudentDTO.
 * Handles entity-DTO transformation logic to separate database model from API contracts.
 */
public class StudentMapper {

    /**
     * Converts StudentDTO to Student entity.
     * Used when creating a new Student from client data.
     */
    public static Student toEntity(StudentDTO dto) {
        if (dto == null) {
            return null;
        }

        Student student = new Student();
        student.setName(dto.getName());
        student.setMobile(dto.getMobile());
        student.setEmail(dto.getEmail());
        student.setAddress(dto.getAddress());

        // If courseId is added to DTO in future
       
        if (dto.getCourseId() != null) {
            Course course = new Course();
            course.setId(dto.getCourseId());
            student.setCourse(course);
        }
       

        return student;
    }

    /**
     * Converts Student entity to StudentDTO.
     * Used for sending student data back to client.
     */
    public static StudentDTO toDTO(Student student) {
        if (student == null) {
            return null;
        }

        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setMobile(student.getMobile());
        dto.setEmail(student.getEmail());
        dto.setAddress(student.getAddress());

        // If courseId is needed in DTO in future
      
        if (student.getCourse() != null) {
            dto.setCourseId(student.getCourse().getId());
        }
        

        return dto;
    }

    /**
     * Updates an existing Student entity with data from DTO.
     * Used during student update operations.
     */
    public static void updateEntityFromDTO(StudentDTO dto, Student student) {
        if (dto == null || student == null) {
            return;
        }

        student.setName(dto.getName());
        student.setMobile(dto.getMobile());
        student.setEmail(dto.getEmail());
        student.setAddress(dto.getAddress());

        // Optional: Handle course change if needed
        
        if (dto.getCourseId() != null) {
            Course course = new Course();
            course.setId(dto.getCourseId());
            student.setCourse(course);
        }
        
    }
}