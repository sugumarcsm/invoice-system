package com.payilagam.invoicesystem.controller;

import com.payilagam.invoicesystem.dto.CourseDto;
import com.payilagam.invoicesystem.mapper.CourseMapper;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.response.ApiResponse;
import com.payilagam.invoicesystem.service.CourseService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }
    /**
     * POST - Create a new course
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CourseDto>> createCourse(@Valid @RequestBody CourseDto courseDto) {
        Course savedCourse = courseService.createCourse(courseDto);
        CourseDto responseDto = CourseMapper.toDto(savedCourse);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Course created successfully", responseDto));
    }
    /**
     * GET - All courses
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseDto>>> getAllCourses() {
        List<CourseDto> courseDtos = courseService.getAllCourseDtos();
        return ResponseEntity.ok(
                new ApiResponse<>(HttpStatus.OK.value(), "Courses fetched successfully", courseDtos)
        );
    }


    /**
     * GET course by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDto>> getCourseById(@PathVariable Long id) {
        try {
            Course course = courseService.getCourseById(id);
            CourseDto courseDto = CourseMapper.toDto(course);
            return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Course found", courseDto));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(HttpStatus.NOT_FOUND.value(), e.getMessage(), null));
        }
    }

    /**
     * UPDATE course by ID using CourseDto
     */
    /**
     * PUT - Update existing course by ID
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseDto>> updateCourse(@PathVariable Long id,
                                                                @Valid @RequestBody Course courseDto) {
        Course updatedCourse = courseService.updateCourse(id, courseDto);
        CourseDto updatedDto = CourseMapper.toDto(updatedCourse);

        return ResponseEntity.ok(
                new ApiResponse<>(HttpStatus.OK.value(), "Course updated successfully", updatedDto)
        );
    }

    /**
     * DELETE course by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        boolean deleted = courseService.deleteCourse(id);
        if (deleted) {
            return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Course deleted successfully", null));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(HttpStatus.NOT_FOUND.value(), "Course not found", null));
        }
    }

    /**
     * TOGGLE active/inactive status of a course
     */
    @PutMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<CourseDto>> toggleCourseStatus(@PathVariable Long id) {
        Optional<Course> updatedCourse = courseService.toggleCourseStatus(id);
        if (updatedCourse.isPresent()) {
            CourseDto updatedDto = CourseMapper.toDto(updatedCourse.get());
            return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Course status toggled", updatedDto));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(HttpStatus.NOT_FOUND.value(), "Course not found", null));
        }
    }

    /**
     * SEARCH courses by title (partial match)
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CourseDto>>> searchCoursesByTitle(@RequestParam String title) {
        List<Course> results = courseService.searchCoursesByTitle(title);
        List<CourseDto> resultDtos = results.stream().map(CourseMapper::toDto).toList();
        return ResponseEntity.ok(
                new ApiResponse<>(HttpStatus.OK.value(), "Courses matching title found", resultDtos)
        );
    }
}