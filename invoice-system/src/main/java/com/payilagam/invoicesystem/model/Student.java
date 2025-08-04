package com.payilagam.invoicesystem.model;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.payilagam.invoicesystem.model.Course;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Entity class representing a student in the system.
 * This class maps to the "students" table in the database.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "students", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email"),
    @UniqueConstraint(columnNames = "mobile")
})
public class Student {

    // Primary key, auto-generated
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Name of the student - cannot be blank and max 100 characters
    //NotBlank- ethavathu values irukkanum ,
    //NotEmpty- empty "",null   irukka kudathu but space irukkalam,
    //@NotNull-null mattum irukka kudathu 
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name can be max 100 characters")
    @Column(nullable = false, length = 100)
	private String name;

    // Mobile number - must be exactly 10 digits
    @Pattern(regexp = "\\d{10}", message = "Mobile number must be 10 digits")
    @Size(min = 10, max = 10, message = "Mobile number must be exactly 10 digits")
    @Column(nullable = false, length = 10)
    private String mobile;

    // Email address - required and unique
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email can be max 100 characters")
    @Column(nullable = false, length = 100)
    private String email;

    // Address of the student - required and max 200 characters
    @NotBlank(message = "Address is required")
    @Size(max = 200, message = "Address can be max 200 characters")
    private String address;

    // Whether the student is active (used for soft delete)
    @Column(nullable = false)
    private boolean isActive = true;

    // Audit field - created timestamp
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Audit field - last updated timestamp
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationship: One student can have many enrollments
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Enrollment> enrollments;


    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL) //,orphanRemoval = true)
    @JsonManagedReference
    private List<Invoice> invoices = new ArrayList<>();
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @Version 
    private Integer Version;
    // Default constructor
    public Student() {}

    // Parameterized constructor
    public Student(String name, String mobile, String email, String address) {
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.isActive = true;
    }

    // Getters and setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Enrollment> getEnrollments() { return enrollments; }
    public void setEnrollments(List<Enrollment> enrollments) { this.enrollments = enrollments; }

    public List<Invoice> getInvoices() { return invoices; }
    public void setInvoices(List<Invoice> invoices) { this.invoices = invoices; }
    
    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    // Set audit timestamps automatically before insert
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Set updated timestamp automatically before update
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Compare by ID only
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Log-friendly output
    @Override
    public String toString() {
        return "Student{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", mobile='" + mobile + '\'' +
               ", email='" + email + '\'' +
               ", address='" + address + '\'' +
               ", isActive=" + isActive +
               ", createdAt=" + createdAt +
               ", updatedAt=" + updatedAt +
               '}';
        
        
    }
 // Return course name safely
    public String getCourseName() {
        return (course != null) ? course.getCourseName() : null;
    }

    // Return student email (used in invoice)
    public String getContactEmail() {
        return this.email;
    }

    // Return student mobile (used in invoice)
    public String getContactPhone() {
        return this.mobile;
    }
}