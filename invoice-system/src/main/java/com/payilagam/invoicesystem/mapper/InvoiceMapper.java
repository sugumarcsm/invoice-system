package com.payilagam.invoicesystem.mapper;

import com.payilagam.invoicesystem.dto.InvoiceDTO;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;

public class InvoiceMapper {

    // -------------------- ENTITY → DTO --------------------
    public static InvoiceDTO mapToDTO(Invoice invoice) {
        if (invoice == null) {
            return null;
        }

        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setAmount(invoice.getAmount());
        dto.setTax(invoice.getTax());
        dto.setDiscount(invoice.getDiscount());
        dto.setNetAmount(invoice.getNetAmount());
        dto.setDate(invoice.getDate());
        dto.setStatus(invoice.getStatus());
        dto.setPaymentMethod(invoice.getPaymentMethod());
        dto.setGstNumber(invoice.getGstNumber());
        dto.setDescription(invoice.getDescription());
        dto.setCreatedBy(invoice.getCreatedBy());
        dto.setStudentName(invoice.getStudentName());
        dto.setCourseName(invoice.getCourseName());
        dto.setCreatedDate(invoice.getCreatedDate());
        dto.setContactEmail(invoice.getContactEmail());
        dto.setContactPhone(invoice.getContactPhone());
        dto.setSignatureUrl(invoice.getSignatureUrl());

        // Set Student ID
        if (invoice.getStudent() != null) {
            dto.setStudentId(invoice.getStudent().getId());
        }

        // Set Course ID
        if (invoice.getCourse() != null) {
            dto.setCourseId(invoice.getCourse().getId());
        }

        return dto;
    }

    // -------------------- DTO → ENTITY --------------------
    public static Invoice mapToEntity(InvoiceDTO dto, Student student, Course course) {
        if (dto == null) {
            return null;
        }

        Invoice invoice = new Invoice();
        invoice.setId(dto.getId());
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setAmount(dto.getAmount());
        invoice.setTax(dto.getTax());
        invoice.setDiscount(dto.getDiscount());
        invoice.setNetAmount(dto.getNetAmount());
        invoice.setDate(dto.getDate());
        invoice.setStatus(dto.getStatus());
        invoice.setPaymentMethod(dto.getPaymentMethod());
        invoice.setGstNumber(dto.getGstNumber());
        invoice.setDescription(dto.getDescription());
        invoice.setCreatedBy(dto.getCreatedBy());
        invoice.setStudentName(dto.getStudentName());
        invoice.setCourseName(dto.getCourseName());
        invoice.setContactEmail(dto.getContactEmail());
        invoice.setContactPhone(dto.getContactPhone());
        invoice.setSignatureUrl(dto.getSignatureUrl());

        // Set student and course entities
        invoice.setStudent(student);
        invoice.setCourse(course);

        return invoice;
    }
}