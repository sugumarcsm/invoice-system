package com.payilagam.invoicesystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payilagam.invoicesystem.model.Payment;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.PaymentRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    // Save a payment to the database
    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    // Get all payments from the database
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get all payments made by a particular student
    public List<Payment> getPaymentsByStudent(Student student) {
        return paymentRepository.findByStudent(student);
    }

    // Delete a payment by its ID
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }
}