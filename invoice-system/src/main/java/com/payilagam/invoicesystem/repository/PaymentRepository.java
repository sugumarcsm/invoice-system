package com.payilagam.invoicesystem.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.payilagam.invoicesystem.model.Payment;
import com.payilagam.invoicesystem.model.Student;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Custom method to find payments made by a specific student
    List<Payment> findByStudent(Student student);
}

/*Explanation:

JpaRepository<Payment, Long>
→ Payment is the entity class.
→ Long is the type of the primary key.

findByStudent(Student student)
→ Returns all payments related to the given student.
		*/