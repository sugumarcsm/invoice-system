package com.payilagam.invoicesystem.service;

import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.payilagam.invoicesystem.config.InstituteConfig;
import com.payilagam.invoicesystem.dto.InvoiceDTO;
import com.payilagam.invoicesystem.mapper.InvoiceMapper;
import com.payilagam.invoicesystem.model.Course;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.InvoiceStatus;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.CourseRepository;
import com.payilagam.invoicesystem.repository.InvoiceRepository;
import com.payilagam.invoicesystem.repository.StudentRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.*;

import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


@Service
public class InvoiceServiceImpl implements InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private EmailService emailService;


    @Autowired
    private StudentRepository studentRepository;
    @Value("${invoice.gst.percentage}")
    private double gstPercentage;

    @Override
    @Transactional
    public InvoiceDTO createInvoice(InvoiceDTO dto) {

        // 1. Fetch student from DB
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + dto.getStudentId()));

        // 2. Fetch course from DB
        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + dto.getCourseId()));

        // 3. Map DTO to Entity and set course/student
        Invoice invoice = InvoiceMapper.mapToEntity(dto, student, course);
        invoice.setCourse(course);
        invoice.setStudentName(student.getName());
        invoice.setCourseName(course.getCourseName());

        // 4. Generate invoice number if not provided
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isEmpty()) {
            invoice.setInvoiceNumber(generateUniqueInvoiceNumber());
        }

        // 5. GST and Net Amount calculation
        double baseAmount = invoice.getAmount();
        double gstAmount = (baseAmount * gstPercentage) / 100.0;
        double netAmount = baseAmount + gstAmount - invoice.getDiscount();

        invoice.setTax(gstAmount);
        invoice.setNetAmount(netAmount);
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setCreatedBy("Admin");

        // 6. Add institute branding info
        invoice.setContactEmail(InstituteConfig.EMAIL);
        invoice.setContactPhone(InstituteConfig.PHONE);
        invoice.setSignatureUrl(InstituteConfig.SIGNATURE_PATH);

        // 7. Set Indian date zone
        invoice.setDate(LocalDate.now(ZoneId.of("Asia/Kolkata")));

        // 8. Save Invoice to DB
        Invoice saved = invoiceRepository.save(invoice);

        // 9. Send basic email (without PDF)
        try {
        	String to = student.getEmail(); // Student email
            String subject = "Payilagam Invoice Confirmation - " + saved.getInvoiceNumber();
            String body = "Hello " + saved.getStudentName() + ",\n\n" +
                          "Your payment of ₹" + saved.getNetAmount() + " for the course \"" + saved.getCourseName() + "\" has been received.\n\n" +
                          "Invoice Number : " + saved.getInvoiceNumber() + "\n" +
                          "Payment Method : " + saved.getPaymentMethod() + "\n" +
                          "Date           : " + saved.getDate() + "\n\n" +
                          "Thank you,\nPayilagam Academy.";

            emailService.sendEmail(to, subject, body);
            System.out.println("✅ Basic invoice email sent.");
        } catch (Exception e) {
            System.err.println("❌ Basic mail sending failed: " + e.getMessage());
        }

        // 10. Generate PDF
        try {
            File file = generateInvoicePdfFile(saved.getId());
            if (file.exists() && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(file);
                } catch (Exception e) {
                    System.out.println("PDF open error: " + e.getMessage());
                }
            } else {
                System.err.println("Desktop not supported or file missing. Skipping auto-open.");
            }
        } catch (Exception e) {
            System.err.println("PDF generation error: " + e.getMessage());
        }

        // 11. Send email with PDF attachment
        try {
            ByteArrayInputStream pdfStream = new ByteArrayInputStream(generateInvoicePdfInMemory(saved.getId()).toByteArray());

            emailService.sendInvoiceEmail(
            		 student.getEmail(),
                    "Payilagam Invoice - " + saved.getInvoiceNumber(),
                    "Dear " + saved.getStudentName() + ",\n\nPlease find your invoice attached.\n\nThanks,\nPayilagam Team",
                    pdfStream,
                    saved.getInvoiceNumber() + ".pdf"
            );
            System.err.println(" Invoice PDF email sent.");
        } catch (Exception e) {
            System.err.println("❌ Invoice PDF email failed: " + e.getMessage());
        }

        // 12. Return DTO
        return InvoiceMapper.mapToDTO(saved);
    }

    @Override
    public void sendInvoicesToAllStudents(List<Long> studentIds) {
        for (Long studentId : studentIds) {
            try {
                Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

                Invoice invoice = invoiceRepository.findTopByStudentIdOrderByCreatedDateDesc(studentId)
                    .orElseThrow(() -> new RuntimeException("No invoice found for student: " + studentId));

                ByteArrayOutputStream pdfBytes = generateInvoicePdfInMemory(invoice.getId());

                String htmlBody = "<h2>Payilagam Invoice</h2>"
                        + "<p>Dear <b>" + student.getName() + "</b>,</p>"
                        + "<p>Attached is your invoice <b>" + invoice.getInvoiceNumber()
                        + "</b> for course <b>" + invoice.getCourseName() + "</b>.</p>"
                        + "<br><p>Thanks,<br><b>Payilagam Team</b></p>";

                emailService.sendInvoiceEmail(
                    student.getEmail(), // ✅ send to student email
                    "Your Invoice - " + invoice.getInvoiceNumber(),
                    htmlBody,
                    new ByteArrayInputStream(pdfBytes.toByteArray()),
                    invoice.getInvoiceNumber() + ".pdf"
                );

                System.out.println("✅ Email sent to: " + student.getEmail());

            } catch (Exception e) {
                System.err.println("❌ Failed for student ID " + studentId + ": " + e.getMessage());
            }
        }
    }


    private String generateUniqueInvoiceNumber() {
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int randomNum = (int) (Math.random() * 9000) + 1000;
        return "INV" + timestamp + randomNum;
    }

    public File generateInvoicePdfFile(Long invoiceId) throws IOException, DocumentException {
        Invoice invoice = invoiceRepository.findById(invoiceId)
        		
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

       
        String folderPath = "invoices";
        File dir = new File(folderPath);
        if (!dir.exists()) dir.mkdirs();

        String fileName = "invoice_" + invoiceId + ".pdf";
        File file = new File(dir, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, fos);
            doc.open();

            doc.add(new Paragraph("========== Invoice =========="));
            doc.add(new Paragraph("Invoice ID     : " + invoice.getId()));
            doc.add(new Paragraph("Invoice Number : " + invoice.getInvoiceNumber()));
            doc.add(new Paragraph("Student Name   : " + invoice.getStudent().getName()));
            doc.add(new Paragraph("CourseName     : " + invoice.getCourseName()));
            doc.add(new Paragraph("Amount         : ₹" + invoice.getAmount()));
            doc.add(new Paragraph("Tax (GST)      : ₹" + invoice.getTax()));
            doc.add(new Paragraph("Discount       : ₹" + invoice.getDiscount()));
            doc.add(new Paragraph("Net Amount     : ₹" + invoice.getNetAmount()));
            doc.add(new Paragraph("Payment Method : " + invoice.getPaymentMethod()));
            doc.add(new Paragraph("Status         : " + invoice.getStatus()));
            doc.add(new Paragraph("Date           : " + invoice.getDate()));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("========== Institute Info =========="));
            doc.add(new Paragraph("Institute       : " + InstituteConfig.INSTITUTE_NAME));
            doc.add(new Paragraph("Address         : " + InstituteConfig.ADDRESS_LINE));
            doc.add(new Paragraph("Contact Email   : " + invoice.getContactEmail()));
            doc.add(new Paragraph("Contact Phone   : " + invoice.getContactPhone()));
            doc.add(new Paragraph("GST Number      : " + InstituteConfig.GST_NUMBER));
            doc.add(new Paragraph("PAN Number      : " + InstituteConfig.PAN));

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Thank you for choosing " + InstituteConfig.INSTITUTE_NAME + "!"));
            doc.close();
        }

        return file;
    }

    @Override
    @SuppressWarnings("unused")
    public ByteArrayOutputStream generateInvoicePdfInMemory(Long invoiceId) throws IOException, DocumentException { Invoice invoice = invoiceRepository.findById(invoiceId) 
    .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + invoiceId)); 
    
    Student student = invoice.getStudent();

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    Document doc = new Document();
    PdfWriter writer = PdfWriter.getInstance(doc, outputStream);
    doc.open();

    // 1. Add Logo at the top right
    try {
        String logoPath = "src/main/resources/signature/payilagam.png";
        Image logo = Image.getInstance(logoPath);
        logo.scaleToFit(100, 50);
        logo.setAlignment(Image.ALIGN_RIGHT);
        doc.add(logo);
    } catch (Exception e) {
        System.out.println("Logo not found: " + e.getMessage());
    }

    doc.add(new Paragraph(" "));
    doc.add(new Paragraph("INVOICE DETAILS", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));

    doc.add(new Paragraph(" ")); // Add space

    //  2. Create Invoice Table
    PdfPTable table = new PdfPTable(2); // 2 columns
    table.setWidthPercentage(100);
    table.setSpacingBefore(10f);
    table.setSpacingAfter(10f);

    // Bold font for header cells
    Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);

    table.addCell(new PdfPCell(new Paragraph("Invoice ID", boldFont)));
    table.addCell(String.valueOf(invoice.getId()));

    table.addCell(new PdfPCell(new Paragraph("Invoice Number", boldFont)));
    table.addCell(invoice.getInvoiceNumber());

    table.addCell(new PdfPCell(new Paragraph("Student Name", boldFont)));
    table.addCell(student.getName());

    table.addCell(new PdfPCell(new Paragraph("Course", boldFont)));
    table.addCell(invoice.getCourseName());

    table.addCell(new PdfPCell(new Paragraph("Amount", boldFont)));
    table.addCell("₹" + invoice.getAmount());

    table.addCell(new PdfPCell(new Paragraph("Discount", boldFont)));
    table.addCell("₹" + invoice.getDiscount());

    table.addCell(new PdfPCell(new Paragraph("GST", boldFont)));
    table.addCell("₹" + invoice.getTax());

    table.addCell(new PdfPCell(new Paragraph("Net Amount", boldFont)));
    table.addCell("₹" + invoice.getNetAmount());

    table.addCell(new PdfPCell(new Paragraph("Date", boldFont)));
    table.addCell(invoice.getDate().toString());

    doc.add(table);

    //  3. Add QR Code (bottom right)
    try {
        String qrContent = "Invoice: " + invoice.getInvoiceNumber()
                + "\nName: " + student.getName()
                + "\nAmount: ₹" + invoice.getAmount();

        com.google.zxing.Writer qrWriter = new com.google.zxing.qrcode.QRCodeWriter();
        BitMatrix matrix = qrWriter.encode(qrContent, com.google.zxing.BarcodeFormat.QR_CODE, 100, 100);

        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(matrix);
        Image qrImage = Image.getInstance(bufferedImage, null);
        qrImage.setAlignment(Image.ALIGN_RIGHT);
        doc.add(qrImage);
    } catch (Exception e) {
        System.out.println("QR Code failed: " + e.getMessage());
    }

    doc.close();
    return outputStream;

    }
  
        @Override
        public ByteArrayOutputStream zipInvoicesByIds(List<Long> invoiceIds) throws IOException, DocumentException {
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zos = new ZipOutputStream(zipOutputStream);

            for (Long id : invoiceIds) {
                Invoice invoice = invoiceRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + id));
                Student student = invoice.getStudent();

                ByteArrayOutputStream pdfBytes = generateInvoicePdfInMemory(id);

                String studentName = student.getName().replaceAll("[^a-zA-Z0-9]", "_");
                String invoiceNumber = invoice.getInvoiceNumber().replaceAll("[^a-zA-Z0-9\\-]", "_");
                String invoiceDate = invoice.getDate().toString();
                String courseName = (invoice.getCourseName() != null) 
                        ? invoice.getCourseName().replaceAll("[^a-zA-Z0-9]", "_") 
                        : "Course";

                String customFileName = studentName + "_" + invoiceNumber + "_" + invoiceDate + "_" + courseName + ".pdf";

                zos.putNextEntry(new ZipEntry(customFileName));
                zos.write(pdfBytes.toByteArray());
                zos.closeEntry();
            }

            zos.close();
            return zipOutputStream;
        }


    //  2. Save invoice directly
    @Override
    public Invoice saveInvoice(Invoice invoice) {
        if (invoice.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        if (invoice.getDiscount() < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }

        if (invoice.getDate() == null) {
            invoice.setDate(LocalDate.now());
        }

        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isEmpty()) {
            invoice.setInvoiceNumber(generateUniqueInvoiceNumber());
        }
        
        if (invoice.getStatus() == null) {
            invoice.setStatus(InvoiceStatus.PENDING); // or your default
        }

        double baseAmount = invoice.getAmount();
        double gstAmount = (baseAmount * gstPercentage) / 100.0;
        double netAmount = baseAmount + gstAmount - invoice.getDiscount();

        invoice.setTax(gstAmount);
        invoice.setNetAmount(netAmount);

        return invoiceRepository.save(invoice);
    }

    //  3. Get all raw invoice entities
    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    //  4. Get invoice by ID
    @Override
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id).orElse(null);
    }

    //  5. Get invoices by student
    @Override
    public List<Invoice> getInvoicesByStudent(Student student) {
        return invoiceRepository.findByStudent(student);
    }

    //  6. Get invoice by invoice number
    @Override
    public Invoice getInvoiceByNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber);
    }

    //  7. Delete invoice by ID
    @Override
    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }
    

    //  8. Get all invoices as DTOs (used for API response)
    @Override
    public List<InvoiceDTO> getAllInvoicesAsDTOs() {
        return invoiceRepository.findAll().stream()
                .map(InvoiceMapper::mapToDTO)
                .collect(Collectors.toList());
    }

  /*  //  9. Utility method to generate unique invoice number
    private String generateUniqueInvoiceNumber() {
        String datePart = LocalDate.now().toString().replace("-", "");
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "INV-" + datePart + "-" + randomPart;
    }
    */
  
    
 //  10. Get invoice by ID with exception handling (used for controller)
    @Override
    public Invoice getInvoice(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + invoiceId));
    }

    @Override
    public Invoice getLatestInvoiceForStudent(Long studentId) {
        return invoiceRepository.findTopByStudentIdOrderByCreatedDateDesc(studentId)
                .orElseThrow(() -> new RuntimeException("Invoice not found for student ID: " + studentId));
    }
    
    @Override
    public Invoice createInvoiceForStudent(Student student) {
        Invoice invoice = new Invoice();
        invoice.setStudent(student);
        invoice.setDate(LocalDate.now());
        invoice.setInvoiceNumber(generateUniqueInvoiceNumber());

        double baseAmount = 1000.0; // You can customize or fetch from student/course
        double gstAmount = (baseAmount * gstPercentage) / 100.0;
        double netAmount = baseAmount + gstAmount;

        invoice.setAmount(baseAmount);
        invoice.setTax(gstAmount);
        invoice.setNetAmount(netAmount);

        return invoiceRepository.save(invoice);
    }

    @Override
    public InvoiceDTO updateInvoice(Long id, InvoiceDTO dto) {
        Invoice existingInvoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with ID: " + id));

        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + dto.getStudentId()));

        // Update invoice fields from DTO
        existingInvoice.setStudent(student);
        existingInvoice.setAmount(dto.getAmount());
        existingInvoice.setDiscount(dto.getDiscount());
        existingInvoice.setDate(dto.getDate() != null ? dto.getDate() : LocalDate.now());
        existingInvoice.setStatus(dto.getStatus());

        // Recalculate GST and Net Amount
        double baseAmount = existingInvoice.getAmount();
        double gstAmount = (baseAmount * gstPercentage) / 100.0;
        double netAmount = baseAmount + gstAmount - existingInvoice.getDiscount();

        existingInvoice.setTax(gstAmount);
        existingInvoice.setNetAmount(netAmount);

        // Save and return updated invoice as DTO
        Invoice updated = invoiceRepository.save(existingInvoice);
        return InvoiceMapper.mapToDTO(updated);
    }

	
	
}