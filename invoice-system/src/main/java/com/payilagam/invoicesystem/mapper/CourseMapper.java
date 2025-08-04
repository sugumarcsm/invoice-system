package com.payilagam.invoicesystem.mapper;

import com.payilagam.invoicesystem.dto.CourseDto;
import com.payilagam.invoicesystem.model.Course;

public class CourseMapper {

    // Convert Entity -> DTO
    public static CourseDto toDto(Course course) {
        if (course == null) return null;

        CourseDto dto = new CourseDto();
        dto.setId(course.getId());
        dto.setName(course.getCourseName());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setDurationInHours(course.getDurationInHours());
        dto.setFee(course.getFee());
        dto.setActive(course.isActive());
        dto.setCreatedAt(course.getCreatedAt());
        dto.setUpdatedAt(course.getUpdatedAt());
        return dto;
    }

    // Convert DTO -> Entity
    public static Course toEntity(CourseDto dto) {
        if (dto == null) return null;

        Course course = new Course();
        course.setId(dto.getId()); // Optional — can skip if ID is auto-generated
        course.setCourseName(dto.getName());
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setDurationInHours(dto.getDurationInHours());
        course.setFee(dto.getFee());
        course.setActive(dto.isActive());
        // Don't set createdAt / updatedAt manually here unless needed
        return course;
    }
    
    
}