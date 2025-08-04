package com.payilagam.invoicesystem.service;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.codec.Base64.InputStream;
import com.payilagam.invoicesystem.dto.InvoiceDTO;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;

public interface InvoiceService {

    // 1. Create an invoice using DTO (for controller/frontend)
    InvoiceDTO createInvoice(InvoiceDTO dto);

    // 2. Get all invoices as DTOs (for controller/frontend)
    List<InvoiceDTO> getAllInvoicesAsDTOs();

    // 3. Save an invoice using entity (for internal logic/testing)
    Invoice saveInvoice(Invoice invoice);

    // 4. Get all invoices as entities
    List<Invoice> getAllInvoices();

    // 5. Get invoice by its database ID
    Invoice getInvoiceById(Long id);

    // 6. Get invoice by unique invoice number
    Invoice getInvoiceByNumber(String invoiceNumber);

    // 7. Get all invoices of a specific student
    List<Invoice> getInvoicesByStudent(Student student);

    // 8. Delete invoice by ID
    void deleteInvoice(Long id);

    // 9. Update an existing invoice by ID
    InvoiceDTO updateInvoice(Long id, InvoiceDTO dto);
    
    Invoice createInvoiceForStudent(Student student);
    
    Invoice getLatestInvoiceForStudent(Long studentId);

	Invoice getInvoice(Long invoiceId);

	ByteArrayOutputStream zipInvoicesByIds(List<Long> invoiceIds) throws IOException, DocumentException;
	//ByteArrayOutputStream zipInvoicesByIds(List<Long> invoiceIds) throws IOException, DocumentException;
//	File generateInvoicePdf(Long invoiceId) throws Exception;



	File generateInvoicePdfFile(Long invoiceId) throws IOException, DocumentException;

	ByteArrayOutputStream generateInvoicePdfInMemory(Long invoiceId) throws IOException, DocumentException;

	void sendInvoicesToAllStudents(List<Long> studentIds);


	

	

	

	
	
}