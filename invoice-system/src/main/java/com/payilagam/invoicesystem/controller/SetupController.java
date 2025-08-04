package com.payilagam.invoicesystem.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payilagam.invoicesystem.dto.EnrollmentDTO;
import com.payilagam.invoicesystem.dto.SetupRequestDto;
import com.payilagam.invoicesystem.mapper.CourseMapper;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.response.ApiResponse;
import com.payilagam.invoicesystem.service.CourseService;
import com.payilagam.invoicesystem.service.EnrollmentService;
import com.payilagam.invoicesystem.service.InvoicePdfService;
import com.payilagam.invoicesystem.service.InvoiceService;
import com.payilagam.invoicesystem.service.StudentService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api/setup")
@CrossOrigin(origins = "*")
public class SetupController {

    private static final Logger logger = LoggerFactory.getLogger(SetupController.class);

    private final CourseService courseService;
    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;

    public SetupController(CourseService courseService, StudentService studentService,
                           EnrollmentService enrollmentService, InvoiceService invoiceService,
                           InvoicePdfService invoicePdfService) {
        this.courseService = courseService;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.invoiceService = invoiceService;
        this.invoicePdfService = invoicePdfService;
    }

    @PostMapping("/all")
    public ResponseEntity<ApiResponse<Map<String, Object>>> setupAll(@RequestBody SetupRequestDto request) {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            logger.info("Starting full setup...");

            // 1. Course
            Course savedCourse = courseService.createCourse(request.getCourseDto());
            logger.debug("Course saved: {}", savedCourse);
            result.put("course", CourseMapper.toDto(savedCourse));

            // 2. Student
            Student savedStudent = studentService.saveStudent(request.getStudent(), savedCourse.getId());
            logger.debug("Student saved: {}", savedStudent);
            result.put("student", savedStudent);

            // 3. Enrollment
            EnrollmentDTO enrollmentDTO = new EnrollmentDTO(savedStudent.getId(), savedCourse.getId(), null, null, null, null, null);
            EnrollmentDTO enrolled = enrollmentService.createEnrollment(enrollmentDTO);
            logger.debug("Enrollment completed: {}", enrolled);
            result.put("enrollment", enrolled);

            // 4. Invoice
            Invoice invoice = invoiceService.createInvoiceForStudent(savedStudent);
            logger.debug("Invoice created: {}", invoice);

       //     invoicePdfService.generateInvoicePdf(invoice.getId());
            logger.info("Invoice PDF generated for ID: {}", invoice.getId());
            result.put("invoiceId", invoice.getId());

            logger.info("Setup completed successfully.");
            return ResponseEntity.ok(new ApiResponse<>(200, "All created successfully", result));
        } catch (Exception e) {
            logger.error("Setup failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Setup failed: " + e.getMessage(), null));
        }
    }
}