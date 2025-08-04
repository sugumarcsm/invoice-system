package com.payilagam.invoicesystem.dto;


/**
 * Simple DTO for listing student name and mobile only.
 */
public class StudentBasicDTO {
    private String name;
    private String mobile;

    public StudentBasicDTO(String name, String mobile) {
        this.name = name;
        this.mobile = mobile;
    }

    public String getName() {
        return name;
    }

    public String getMobile() {
        return mobile;
    }

    @Override
    public String toString() {
        return "StudentBasicDTO{name='" + name + "', mobile='" + mobile + "'}";
    }
}
