package com.payilagam.invoicesystem.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    // Primary key for the user table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Username for login
    private String username;

    // Password for authentication (you can hash this later)
    private String password;

    // Role of the user (e.g., ADMIN or USER)
    private String role;
    private String email;

    // Default constructor
    public User() {}

    // Parameterized constructor
    public User(Long id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }
}