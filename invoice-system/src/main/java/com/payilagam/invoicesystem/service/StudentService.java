package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.dto.StudentBasicDTO;
import com.payilagam.invoicesystem.model.Student;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {

    // Save student and auto-generate invoice
    Student saveStudent(Student student, Long courseId);

    // Get student by ID
    Student getStudent(Long id);

    // Update student details
    Student updateStudent(Long id, Student updatedStudent);

    // Delete student by ID
    void deleteStudent(Long id);

    // Get all students (no pagination)
    List<Student> getAllStudents();

    // Get all students with pagination
    Page<Student> getAllStudents(Pageable pageable);

    // Get sorted list of students by field (asc or desc)
    List<Student> getSortedStudents(String sortBy, String order);

    // Search by name or mobile (partial match)
 //   List<Student> searchByNameOrMobile(String query);
    
    List<StudentBasicDTO> searchStudentNamesAndMobiles(String query);


	Student saveStudentWithInvoice(@Valid Student student, Long courseId) throws Exception;

	Student createStudent(Student student, Long courseId);

	Page<StudentBasicDTO> getPaginatedStudentNamesAndMobiles(Pageable pageable);
	
	  Page<Student> searchStudents(String query, Pageable pageable);
}