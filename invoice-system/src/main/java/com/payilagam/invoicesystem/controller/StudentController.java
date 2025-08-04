package com.payilagam.invoicesystem.controller;

import com.payilagam.invoicesystem.InvoiceSystemApplication;
import com.payilagam.invoicesystem.dto.StudentBasicDTO;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.response.ApiResponse;
import com.payilagam.invoicesystem.service.CourseServiceImpl;
import com.payilagam.invoicesystem.service.InvoicePdfService;
import com.payilagam.invoicesystem.service.InvoiceService;
import com.payilagam.invoicesystem.service.StudentService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;


/**
 * Controller for managing student-related operations.
 */
@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final InvoiceSystemApplication invoiceSystemApplication;
    private final CourseServiceImpl courseServiceImpl;
    private final StudentService studentService;
    private final InvoicePdfService invoicePdfService;
    private final InvoiceService invoiceService;

    public StudentController(
            InvoiceSystemApplication invoiceSystemApplication,
            CourseServiceImpl courseServiceImpl,
            StudentService studentService,
            InvoicePdfService invoicePdfService,
            InvoiceService invoiceService
    ) {
        this.invoiceSystemApplication = invoiceSystemApplication;
        this.courseServiceImpl = courseServiceImpl;
        this.studentService = studentService;
        this.invoicePdfService = invoicePdfService;
        this.invoiceService = invoiceService;
    }

    /**
     * Add a student and generate an invoice with PDF.
     */
    @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Student>> addStudent(
            @Valid @RequestBody Student student,
            @RequestParam(defaultValue = "1") Long courseId) {
        try {
        	
            // Save student + link with course through enrollment + create invoice
            Student savedStudent = studentService.saveStudentWithInvoice(student, courseId);
            logger.info("Student created with ID: {}",savedStudent.getId());

           
            return ResponseEntity.ok(new ApiResponse<>(200, "Student and invoice created successfully", savedStudent));
        } catch (Exception e) {
            logger.error("Failed to create student or generate invoice", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Error occurred: " + e.getMessage(), null));
        }
    }
    
   

    /**
     * Get all students with optional pagination.
     * 
     * instead of separate endpoints for sorting and pagination.
     * 
     * Add sorting + Pagination
     */
    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<List<Student>>> getSortedPaginated(//@JsonManagedReference + @JsonBackReference
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction
    ) {
        PageRequest request = PageRequest.of(page, size,
            direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending());

        Page<Student> studentPage = studentService.getAllStudents(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Paginated & Sorted Results", studentPage.getContent()));
    }

    /**
     * Get a single student by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Student>> getStudent(@PathVariable Long id) {
        Student student = studentService.getStudent(id);
        logger.info("Fetched student with ID: {}", id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Student found", student));
    }

    /**
     * Update a student by ID.
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Student>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody Student student) {
        Student updatedStudent = studentService.updateStudent(id, student);
        logger.info("Student updated - ID: {}", id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Student updated successfully", updatedStudent));
    }

    /**
     * Delete a student by ID.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<String>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        logger.info("Student deleted - ID: {}", id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Student deleted successfully", null));
    }

  
     // Search students by name or mobile number.
    
    @GetMapping("/search/basic")
    public ResponseEntity<ApiResponse<List<StudentBasicDTO>>> searchBasicInfo(@RequestParam String query) {
        List<StudentBasicDTO> results = studentService.searchStudentNamesAndMobiles(query);
        return ResponseEntity.ok(new ApiResponse<>(200, "Basic student info", results));
    }
    
    //1000 students recourte ore time la send pannalam
    //http://localhost:8080/api/students/basic/paginated?page=0&size=8
    @GetMapping("/basic/paginated")
    public ResponseEntity<ApiResponse<List<StudentBasicDTO>>> getPaginatedBasicList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentBasicDTO> studentPage = studentService.getPaginatedStudentNamesAndMobiles(pageable);
        return ResponseEntity.ok(new ApiResponse<>(200, "Paginated Basic Data", studentPage.getContent()));
    }

    @GetMapping("/search-paginated")
    public ResponseEntity<ApiResponse<List<Student>>> searchAndPaginate(
        @RequestParam String query,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction
    ) {
        Pageable pageable = PageRequest.of(page, size,
            direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending());

        Page<Student> studentPage = studentService.searchStudents(query, pageable);

        return ResponseEntity.ok(
            new ApiResponse<>(200, "Search + Pagination success", studentPage.getContent())
        );
    }


    /**
     * Get students sorted by a field in ascending or descending order.
     */
    @GetMapping("/sorted")
    public ResponseEntity<ApiResponse<List<Student>>> getSortedStudents(
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String order) {
        List<Student> students = studentService.getSortedStudents(sortBy, order);
        return ResponseEntity.ok(new ApiResponse<>(200, "Sorted students", students));
    }





@GetMapping("/invoice/download/{fileName}")
public void downloadInvoicePdf(@PathVariable String fileName, HttpServletResponse response) throws IOException {
    File file = new File("invoices/" + fileName);

    if (!file.exists()) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        response.getWriter().write("File not found: " + fileName);
        return;
    }

    response.setContentType("application/pdf");
    response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
    response.setContentLength((int) file.length());

    try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(file));
         BufferedOutputStream out = new BufferedOutputStream(response.getOutputStream())) {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
    }
}
    /**
     * Download invoice PDF by name and date (previously generated and stored).
     */
    @GetMapping("/download/{name}/{date}")
    public ResponseEntity<InputStreamResource> downloadInvoice(
            @PathVariable String name,
            @PathVariable String date) throws IOException {

        String filename = name + "_" + date + ".pdf";
        File file = new File("pdfs/" + filename);

        if (!file.exists()) {
            logger.warn("Invoice PDF not found: {}", filename);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
        logger.info("Invoice PDF downloaded: {}", filename);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(file.length())
                .body(resource);
    }

    
    @GetMapping("/download-all-invoices/{studentId}")
    public ResponseEntity<InputStreamResource> downloadAllInvoicesZip(@PathVariable Long studentId) {
        try {
            ByteArrayInputStream zipStream = invoicePdfService.generateAllInvoicesZip(studentId);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=invoices_" + studentId + ".zip");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(zipStream));
        } catch (Exception e) {
            logger.error("Error generating ZIP for student ID: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new InputStreamResource(new ByteArrayInputStream("Error generating ZIP".getBytes())));
        }
    
    }
}