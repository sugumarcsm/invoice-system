package com.payilagam.invoicesystem.controller;

import com.payilagam.invoicesystem.model.Payment;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.StudentRepository;
import com.payilagam.invoicesystem.service.PaymentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private StudentRepository studentRepository;

    // 1. Add Payment to student
    @PostMapping("/add/{studentId}")
    public ResponseEntity<String> addPayment(@PathVariable Long studentId, @RequestBody Payment payment) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        if (optionalStudent.isPresent()) {
            payment.setStudent(optionalStudent.get());
            paymentService.savePayment(payment);
            return ResponseEntity.status(201).body("Payment added successfully");
        } else {
            return ResponseEntity.badRequest().body("Student not found");
        }
    }

    // 2. Get All Payments or view all payment
    @GetMapping("/all")
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

 // 3. Get Payments by Student ID
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Payment>> getPaymentsByStudent(@PathVariable Long studentId) {
        Optional<Student> optionalStudent = studentRepository.findById(studentId);
        if (optionalStudent.isPresent()) {
            List<Payment> payments = paymentService.getPaymentsByStudent(optionalStudent.get());
            return ResponseEntity.ok(payments);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 4. Delete a Payment (optional)
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok("Payment deleted successfully");
    }
}