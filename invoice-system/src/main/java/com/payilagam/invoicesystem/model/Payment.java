package com.payilagam.invoicesystem.model;

import jakarta.persistence.*;

@Entity
@Table(name = "payments")  // This class will map to the 'payments' table in the database
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-generate ID value
    private Long id;

    private int amount;    // Payment amount
    private String date;   // Payment date (in String format like "2025-05-20")
    private String mode;   // Mode of payment (Cash, UPI, Bank Transfer, etc.)
    private String remarks; // Any optional notes or remarks about the payment

    // Many payments can be linked to one student (many-to-one relationship)
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)  // Foreign key column in payments table
    private Student student;

    // === Getters and Setters ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}