package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.dto.CourseDto;
import com.payilagam.invoicesystem.exception.CourseNotFoundException;
import com.payilagam.invoicesystem.exception.DuplicateCourseException;
import com.payilagam.invoicesystem.mapper.CourseMapper;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.repository.CourseRepository;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // CREATE course
    @Override
    public Course createCourse(Course course) {
        logger.info("Creating new course: {}", course.getTitle());

        // Check if a course with the same title already exists
        Optional<Course> existing = courseRepository.findByTitleIgnoreCase(course.getTitle());
        if (existing.isPresent()) {
            logger.warn("Course creation failed - duplicate title: {}", course.getTitle());
            throw new DuplicateCourseException("Course title already exists: " + course.getTitle());
        }

        return courseRepository.save(course);
    }
    
  
    public Course createCourse(CourseDto dto) {
        logger.info("Creating new course from DTO: {}", dto.getTitle());

        // Check for duplicate course by title (case-insensitive)
        Optional<Course> existing = courseRepository.findByTitleIgnoreCase(dto.getTitle());
        if (existing.isPresent()) {
            logger.warn("Course creation failed - duplicate title: {}", dto.getTitle());
            throw new DuplicateCourseException("Course already exists with title: " + dto.getTitle());
        }

        // Convert DTO to Entity
        Course course = CourseMapper.toEntity(dto);
        course.setActive(true); // Set default active status

        // Save course
        Course saved = courseRepository.save(course);
        logger.info("Course successfully created with ID: {}", saved.getId());

        return saved;
    }

   
    public Course updateCourse(Long id, CourseDto dto) {
        logger.info("Updating course with ID: {}", id);

        // Fetch existing course or throw exception
        Course existing = getCourseById(id);

        // Update course fields
        existing.setCourseName(dto.getName());
        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setDurationInHours(dto.getDurationInHours());
        existing.setFee(dto.getFee());

        // Save and return updated course
        Course updated = courseRepository.save(existing);
        logger.info("Course successfully updated with ID: {}", updated.getId());

        return updated;
    }
    // GET all courses
    @Override
    public List<Course> getAllCourses() {
        logger.info("Fetching all courses");
        return courseRepository.findAll();
    }
    
 
    public List<CourseDto> getAllCourseDtos() {
        return courseRepository.findAll()
                .stream()
                .map(CourseMapper::toDto)
                .collect(Collectors.toList());
    }

    // GET course by ID
    @Override
    public Course getCourseById(Long id) {
        logger.info("Fetching course by ID: {}", id);
        return courseRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Course not found with ID: {}", id);
                    return new CourseNotFoundException("Course not found with ID: " + id);
                });
    }

    // UPDATE course
    @Transactional
    @Override
    public Course updateCourse(Long id, Course updatedCourse) {
        logger.info("Updating course with ID: {}", id);

        Course existingCourse = getCourseById(id);
        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setFee(updatedCourse.getFee());
        existingCourse.setActive(updatedCourse.isActive());

        Course savedCourse = courseRepository.save(existingCourse);
        logger.info("Course updated successfully: {}", savedCourse.getId());

        return savedCourse;
    }

    // DELETE course
    @Override
    public boolean deleteCourse(Long id) {
        logger.info("Deleting course with ID: {}", id);
        if (!courseRepository.existsById(id)) {
            logger.warn("Course not found to delete: {}", id);
            return false;
        }
        courseRepository.deleteById(id);
        logger.info("Course deleted successfully: {}", id);
        return true;
    }

    // TOGGLE active/inactive status
    @Transactional
    @Override
    public Optional<Course> toggleCourseStatus(Long id) {
        logger.info("Toggling course status for ID: {}", id);
        Optional<Course> courseOptional = courseRepository.findById(id);

        if (courseOptional.isPresent()) {
            Course course = courseOptional.get();
            course.setActive(!course.isActive());
            Course updated = courseRepository.save(course);
            logger.info("Course status toggled: ID = {}, Active = {}", updated.getId(), updated.isActive());
            return Optional.of(updated);
        } else {
            logger.warn("Course not found with ID: {}", id);
            return Optional.empty();
        }
    }

    // SEARCH by title
    @Override
    public List<Course> searchCoursesByTitle(String title) {
        logger.info("Searching courses by title: {}", title);
        return courseRepository.findByTitleContainingIgnoreCase(title);
    }
}