package com.payilagam.invoicesystem.controller;

import com.itextpdf.text.DocumentException;
import com.payilagam.invoicesystem.dto.InvoiceDTO;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.InvoiceRepository;
import com.payilagam.invoicesystem.response.ApiResponse;
import com.payilagam.invoicesystem.service.EmailService;
import com.payilagam.invoicesystem.service.InvoicePdfService;
import com.payilagam.invoicesystem.service.InvoiceService;
import com.payilagam.invoicesystem.service.InvoiceZipService;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;


@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*")
public class InvoiceController {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceController.class);

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InvoiceZipService invoiceZipService;
    
    @Autowired
    private InvoicePdfService pdfService;

    @Autowired
   private InvoiceRepository invoiceRepository;
    
    
    @Autowired
    private EmailService emailService;
    
    

 // POST: Create new invoice and provide PDF download link
    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceDTO>> createInvoice(@Valid @RequestBody InvoiceDTO invoiceDTO) {
        InvoiceDTO createdInvoice = invoiceService.createInvoice(invoiceDTO);

        String downloadLink = "/api/invoices/" + createdInvoice.getId() + "/pdf";
        createdInvoice.setPdfDownloadUrl(downloadLink); // add this line

        ApiResponse<InvoiceDTO> response = new ApiResponse<>(
            200,
            "Invoice created successfully",
            createdInvoice
        );

        return ResponseEntity.ok(response);
    }
    @PostMapping("/send-email-to-students")
    public String sendEmailToStudents(@RequestBody List<Long> studentIds) {
        invoiceService.sendInvoicesToAllStudents(studentIds);
        return "Invoice emails are being sent...";
    }

    

    @GetMapping("/send-invoice/{id}")
    public String sendInvoiceEmail(@PathVariable Long id) {
        try {
            Invoice invoice = invoiceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Invoice not found"));

            ByteArrayInputStream pdf = pdfService.generateInvoicePdf(invoice);

            //  Send to student email
            String studentEmail = invoice.getStudent().getEmail();

            emailService.sendInvoiceEmail(
                    studentEmail,
                    "Invoice: " + invoice.getInvoiceNumber(),
                    "<p>Hi " + invoice.getStudentName() + ", your invoice is attached.</p>",
                    pdf,
                    invoice.getInvoiceNumber() + ".pdf"
            );

            return " Email sent to " + studentEmail;
        } catch (Exception e) {
            return " Failed to send: " + e.getMessage();
        }
    }

    
    //  1. Download a single invoice PDF by ID
    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<InputStreamResource> downloadInvoice(@PathVariable Long invoiceId) {
        // 1. Find invoice by ID
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceId));

        try {
            // 2. Generate PDF using pdfService
            ByteArrayInputStream bis = pdfService.generateInvoicePdf(invoice);

            // 3. Set response headers
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=" + invoice.getInvoiceNumber() + ".pdf");

            // 4. Return response with PDF stream
            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(bis));

        } catch (Exception e) {
            // 5. Handle error
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }


    //  2. Download all invoices as ZIP for a student
    @GetMapping("/student/{studentId}/invoices/zip")
    public ResponseEntity<InputStreamResource> downloadAllInvoicesZip(@PathVariable Long studentId) {
        try {
            ByteArrayInputStream zipStream = pdfService.generateAllInvoicesZip(studentId);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=Invoices_Student_" + studentId + ".zip");

            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(zipStream));
        } catch (Exception e) {
            throw new RuntimeException("Error generating ZIP of invoices", e);
        }
    }

    @GetMapping("/invoices/{invoiceId}/download")
    public ResponseEntity<InputStreamResource> downloadInvoicePdf(@PathVariable Long invoiceId) {
        try {
            ByteArrayOutputStream pdfStream = invoiceService.generateInvoicePdfInMemory(invoiceId);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfStream.toByteArray());

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=invoice_" + invoiceId + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(inputStream));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PostMapping("/invoice/download-zip")
    public void downloadSelectedInvoicesZip(
            @RequestBody List<Long> invoiceIds,
            HttpServletResponse response) throws IOException, DocumentException {
    	
    
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=selected_invoices.zip");

        try {
            // Generate ZIP in memory
            ByteArrayOutputStream zipStream = invoiceService.zipInvoicesByIds(invoiceIds);

            // Write ZIP to response
            ServletOutputStream outputStream = response.getOutputStream();
            zipStream.writeTo(outputStream);
            outputStream.flush();
        } catch (FileNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("ZIP Failed: " + e.getMessage());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("ZIP Error: " + e.getMessage());
        }
    }
  

    // 2. Get All Invoices (Entity)
    @GetMapping("/all")
    public ApiResponse<List<Invoice>> getAllInvoices() {
        List<Invoice> invoices = invoiceService.getAllInvoices();
        return new ApiResponse<>(HttpStatus.OK.value(), "All invoices fetched", invoices);
    }

    // 3. Get All Invoices as DTO
    @GetMapping("/all-dto")
    public ApiResponse<List<InvoiceDTO>> getAllInvoicesAsDTO() {
        List<InvoiceDTO> dtos = invoiceService.getAllInvoicesAsDTOs();
        return new ApiResponse<>(HttpStatus.OK.value(), "Invoice DTOs fetched", dtos);
    }

    //  4. Get Invoice by ID
    @GetMapping("/{id}")
    public ApiResponse<Invoice> getInvoiceById(@PathVariable Long id) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        if (invoice == null) {
            return new ApiResponse<>(HttpStatus.NOT_FOUND.value(), "Invoice not found with ID: " + id, null);
        }
        return new ApiResponse<>(HttpStatus.OK.value(), "Invoice found", invoice);
    }
    

    @GetMapping("/invoices/download/zip/{studentId}")
    public void downloadStudentInvoicesZip(@PathVariable Long studentId, HttpServletResponse response) {
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=student-" + studentId  +"-invoices.zip");

        try (ServletOutputStream out = response.getOutputStream()) {
            ByteArrayInputStream zipStream = pdfService.generateAllInvoicesZip(studentId);
            out.write(zipStream.readAllBytes());
            out.flush();
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try {
                response.getWriter().write("Error generating ZIP: " + e.getMessage());
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }


   

    @GetMapping("/zip")
    public void downloadAllInvoicesAsZip(@RequestParam("studentId") Long studentId, HttpServletResponse response) {
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=payilagam-invoices.zip");

        try (ByteArrayInputStream zipStream = pdfService.generateAllInvoicesZip(studentId);
             ServletOutputStream outputStream = response.getOutputStream()) {

            zipStream.transferTo(outputStream);
            outputStream.flush();
            System.out.println(" ZIP sent successfully for studentId: " + studentId);

        } catch (Exception e) {
            System.err.println("❌ Failed to generate ZIP: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try {
                response.getWriter().write("ZIP creation failed: " + e.getMessage());
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    //  5. Get Invoice by Invoice Number
    @GetMapping("/number/{invoiceNumber}")
    public ApiResponse<Invoice> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        Invoice invoice = invoiceService.getInvoiceByNumber(invoiceNumber);
        if (invoice == null) {
            return new ApiResponse<>(HttpStatus.NOT_FOUND.value(), "Invoice not found with number: " + invoiceNumber, null);
        }
        return new ApiResponse<>(HttpStatus.OK.value(), "Invoice found", invoice);
    }

    // 6. Delete Invoice by ID
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return new ApiResponse<>(HttpStatus.OK.value(), "Invoice deleted successfully", null);
    }

    // 7. Download Invoice as PDF by ID
    @GetMapping("/pdf/{invoiceId}")
    public void downloadInvoicePDF(@PathVariable Long invoiceId, HttpServletResponse response) throws IOException {
        try {
            ByteArrayOutputStream bis = invoiceService.generateInvoicePdfInMemory(invoiceId); // Now it works
            response.setContentType(MediaType.APPLICATION_PDF_VALUE);
            response.setHeader("Content-Disposition", "attachment; filename=invoice_" + invoiceId + ".pdf");
            IOUtils.copy(new ByteArrayInputStream(bis.toByteArray()), response.getOutputStream());
            response.flushBuffer();
        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.getWriter().write("Error generating PDF: " + e.getMessage());
        }
    }
    }
    
 