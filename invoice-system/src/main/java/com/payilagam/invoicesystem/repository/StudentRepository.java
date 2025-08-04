package com.payilagam.invoicesystem.repository;

import com.payilagam.invoicesystem.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Student entity.
 * Extends JpaRepository to provide CRUD and custom query methods.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find student by email (used for checking duplicate email)
    Optional<Student> findByEmail(String email);
    
    List<Student> findByIsActiveTrue();
    
    
    List<Student> findAll();
    
    Page<Student> findAll(Pageable pageable);
    
    List<Student> findAll(Sort sort);

 // For Search + Pagination
    Page<Student> findByNameContainingIgnoreCaseOrMobileContainingIgnoreCase(
        String name, String mobile, Pageable pageable
    );
    // Search by name or mobile number (partial match, case-insensitive)
    List<Student> findByNameContainingIgnoreCaseOrMobileContainingIgnoreCase(String name, String mobile);
}