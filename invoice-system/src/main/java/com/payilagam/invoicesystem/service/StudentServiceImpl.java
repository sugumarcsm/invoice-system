package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.dto.StudentBasicDTO;
import com.payilagam.invoicesystem.exception.EmailAlreadyExistsException;
import com.payilagam.invoicesystem.exception.InvalidPhoneNumberException;
import com.payilagam.invoicesystem.exception.StudentNotFoundException;
import com.payilagam.invoicesystem.model.*;

import com.payilagam.invoicesystem.repository.*;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service implementation for managing Students and auto-generating their Invoices.
 */
@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepo;
    private final InvoiceRepository invoiceRepo;
    private final CourseRepository courseRepo;
    private final InvoicePdfService invoicePdfService;

    @Autowired
    private EnrollmentRepository enrollmentRepo;
/*
    // Invoice default fields
    private static final String DEFAULT_COURSE_NAME = "Java full stack";
    private static final Double DEFAULT_COURSE_AMOUNT = 20000.0;
    private static final Double DEFAULT_TAX = 3600.0;
    private static final Double DEFAULT_DISCOUNT = 0.0;
    private static final String DEFAULT_PAYMENT_METHOD = "Cash";
    private static final String DEFAULT_GST = "TN1234567890";
    private static final String CREATED_BY = "Admin";
    private static final String CONTACT_EMAIL = "info@payilagam.org";
    private static final String CONTACT_PHONE = "9876543210";

*/
    @Autowired
    public StudentServiceImpl(StudentRepository studentRepo,
                              InvoiceRepository invoiceRepo,
                              CourseRepository courseRepo,
                              InvoicePdfService invoicePdfService) {
        this.studentRepo = studentRepo;
        this.invoiceRepo = invoiceRepo;
        this.courseRepo = courseRepo;
        this.invoicePdfService = invoicePdfService;
    }

    /**
     * Saves a new student and automatically generates an invoice.
     */
    @Transactional
    public Student saveStudentWithInvoice(Student student, Long courseId) throws Exception {
        validateStudentDetails(student);
        log.info("Validated student details: {}", student.getEmail());

        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());
        Student savedStudent = studentRepo.save(student);
        log.info("Student saved: ID={}, Name={}", savedStudent.getId(), savedStudent.getName());
        
        Course course = courseRepo.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found with ID: " + courseId));
        log.info("Course found: ID={}, Name={}", course.getId(), course.getCourseName());

        // Enroll the student if not already enrolled
        if (!enrollmentRepo.existsByStudentAndCourse(savedStudent, course)) {
            Enrollment enrollment = new Enrollment(savedStudent, course, LocalDateTime.now(), EnrollmentStatus.ACTIVE);
            enrollment.setCreatedBy("system");
            enrollmentRepo.save(enrollment);
            log.info("Student enrolled: {}, Course: {}", savedStudent.getName(), course.getCourseName());
        }

        return savedStudent;
    }


    /**
     * Validates student details before saving.
     */
    private void validateStudentDetails(Student student) {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        checkDuplicateEmail(student.getEmail());

        if (student.getMobile() == null || !student.getMobile().matches("\\d{10}")) {
            throw new InvalidPhoneNumberException("Invalid phone number: " + student.getMobile());
        }
    }

    private void checkDuplicateEmail(String email) {
        if (studentRepo.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists: " + email);
        }
    }

    @Override
    public Student getStudent(Long id) {
        log.info("Fetching student by ID: {}", id);
        return studentRepo.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
    }

    @Override
    public Student updateStudent(Long id, Student updatedStudent) {
        Student existingStudent = getStudent(id);

        if (updatedStudent.getName() == null || updatedStudent.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (updatedStudent.getEmail() == null || updatedStudent.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        if (!existingStudent.getEmail().equals(updatedStudent.getEmail()) &&
                studentRepo.findByEmail(updatedStudent.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists: " + updatedStudent.getEmail());
        }

        if (updatedStudent.getMobile() == null || !updatedStudent.getMobile().matches("\\d{10}")) {
            throw new InvalidPhoneNumberException("Invalid phone number: " + updatedStudent.getMobile());
        }

        existingStudent.setName(updatedStudent.getName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setMobile(updatedStudent.getMobile());
        existingStudent.setUpdatedAt(LocalDateTime.now());

        Student updated = studentRepo.save(existingStudent);
        log.info("Student updated: ID={}, Email={}", updated.getId(), updated.getEmail());
        return updated;
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = getStudent(id);
        studentRepo.delete(student);
        log.info("Deleted student with ID: {}", id);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    @Override
    public Page<Student> getAllStudents(Pageable pageable) {
        return studentRepo.findAll(pageable);
    }

    @Override
    public List<Student> getSortedStudents(String sortBy, String order) {
        Sort sort = order.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return studentRepo.findAll(sort);
    }

 

    @Override
    public List<StudentBasicDTO> searchStudentNamesAndMobiles(String query) {
        List<Student> students = studentRepo.findByNameContainingIgnoreCaseOrMobileContainingIgnoreCase(query, query);
        return students.stream()
                .map(s -> new StudentBasicDTO(s.getName(), s.getMobile()))
                .collect(Collectors.toList());
    }

    @Override  //1000 students  recourt ore time la send pannalam 
    public Page<StudentBasicDTO> getPaginatedStudentNamesAndMobiles(Pageable pageable) {
        return studentRepo.findAll(pageable)
                .map(s -> new StudentBasicDTO(s.getName(), s.getMobile()));
    }

    @Override
    public Page<Student> searchStudents(String query, Pageable pageable) {
        return studentRepo.findByNameContainingIgnoreCaseOrMobileContainingIgnoreCase(query, query, pageable);
    }

    
    @Override  
    public Student saveStudent(Student student, Long courseId) {
        log.warn("saveStudent(Student, Long) method not implemented.");
        return null;
    }
    
    @Override
    public Student createStudent(Student student, Long courseId) {
        Course course = courseRepo.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found with ID: " + courseId));

        if (student == null || student.getName() == null || student.getMobile() == null) {
            throw new IllegalArgumentException("Student name and mobile must not be null");
        }

        student.setCourse(course);
        Student created = studentRepo.save(student);
        log.info("Student created with basic info: {}", created.getName());
        return created;
    }
}