package com.payilagam.invoicesystem.repository;

import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    //  Find invoice by invoice number (used for uniqueness check)
    Invoice findByInvoiceNumber(String invoiceNumber);

    //  Get all invoices for a specific student
    List<Invoice> findByStudent(Student student);

    //  Correct method to get latest invoice by studentId
    Optional<Invoice> findTopByStudentIdOrderByCreatedDateDesc(Long studentId);

    //  Get the latest invoice overall
    Invoice findTopByOrderByIdDesc();

    //  Get all invoices by studentId
    List<Invoice> findByStudentId(Long studentId);
}