package com.payilagam.invoicesystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for Student.
 * This class is used for receiving and sending student data through API.
 */
public class StudentDTO {

    private Long id; // Optional for update

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name can be max 100 characters")
    private String studentName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "\\d{10}", message = "Mobile number must be exactly 10 digits")
    private String mobile;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email can be max 100 characters")
    private String email;

    @NotBlank(message = "Address is required")
    @Size(max = 200, message = "Address can be max 200 characters")
    private String address;

    private Long courseId;  // Course association (optional in UI)

    private Boolean isActive = true; // Used for soft delete

    // Constructors
    public StudentDTO() {}

    public StudentDTO(String studentName, String mobile, String email, String address) {
        this.studentName = studentName;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return studentName;
    }

    public void setName(String name) {
        this.studentName = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    // toString
    @Override
    public String toString() {
        return "StudentDTO{" +
                "id=" + id +
                ", name='" + studentName + '\'' +
                ", mobile='" + mobile + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                ", courseId=" + courseId +
                ", isActive=" + isActive +
                '}';
    }
}