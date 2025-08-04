package com.payilagam.invoicesystem.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.payilagam.invoicesystem.config.InstituteConfig;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.model.Student;
import com.payilagam.invoicesystem.repository.InvoiceRepository;
import com.payilagam.invoicesystem.util.GeneratorInvoicePdf;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


import java.util.List;

import javax.imageio.ImageIO;

@Service
public class InvoicePdfService {

	@Autowired
    private final InvoiceRepository invoiceRepository;

  //  @Autowired
   // private GeneratorInvoicePdf pdfGenerator; // Assume this is your PDF utility class
    
    public InvoicePdfService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }
   
    public ByteArrayInputStream generateAllInvoicesZip(Long studentId) {
        List<Invoice> invoices = invoiceRepository.findByStudentId(studentId);

        if (invoices.isEmpty()) {
            throw new RuntimeException("No invoices found for student ID: " + studentId);
        }

        try (ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(zipOut)) {

            int success = 0;
            int failed = 0;

            for (Invoice invoice : invoices) {
                try {
                    //  Set signature before generating PDF
                    invoice.setSignatureUrl(InstituteConfig.SIGNATURE_PATH);

                    //  Generate PDF for current invoice
                    ByteArrayInputStream pdfStream = generateInvoicePdf(invoice);
                    byte[] pdfBytes = pdfStream.readAllBytes();

                    // File name: StudentName_InvoiceNumber.pdf
                    String filename = invoice.getStudentName().replaceAll("\\s+", "_")
                                     + "_" + invoice.getInvoiceNumber() + ".pdf";

                    //  Add PDF to ZIP
                    ZipEntry zipEntry = new ZipEntry(filename);
                    zos.putNextEntry(zipEntry);
                    zos.write(pdfBytes);
                    zos.closeEntry();

                    success++;
                } catch (Exception e) {
                    //  Skip failed invoice, but don't break
                    failed++;
                    System.err.println(" Skipped invoice: " + invoice.getInvoiceNumber() + " | " + e.getMessage());
                }
            }

            zos.finish(); // ✅ Finish writing ZIP
            System.out.println("✅ ZIP ready: Success = " + success + ", Failed = " + failed);

            return new ByteArrayInputStream(zipOut.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("❌ ZIP creation failed: " + e.getMessage(), e);
        }
    }


    @Transactional(readOnly = true)
	public ByteArrayInputStream generateInvoicePdf(Invoice invoice) throws Exception {
    	
      //  Invoice invoice = invoiceRepository.findById(invoiceId)
       //         .orElseThrow(() -> new Exception("Invoice not found with id " + invoiceId));

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter writer = PdfWriter.getInstance(document, out);

        // Watermark + Footer Page Number Event
        writer.setPageEvent(new PdfPageEventHelper() {
            Font watermarkFont = new Font(Font.FontFamily.HELVETICA, 52, Font.BOLD, new BaseColor(200, 200, 200));
            Font footerFont = new Font(Font.FontFamily.HELVETICA, 9);

            @Override
            public void onEndPage(PdfWriter writer, Document document) {
                // Watermark
                Phrase watermark = new Phrase("Payilagam", watermarkFont);
                ColumnText.showTextAligned(writer.getDirectContentUnder(), Element.ALIGN_CENTER, watermark,
                        (document.right() + document.left()) / 2,
                        (document.top() + document.bottom()) / 2, 45);

                // Footer Page Number
                PdfContentByte cb = writer.getDirectContent();
                ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                        new Phrase("Page " + writer.getPageNumber(), footerFont),
                        (document.right() + document.left()) / 2,
                        document.bottom() - 10, 0);
            }
        });

        document.open();

        // Metadata
        document.addTitle("Payilagam Invoice");
        document.addAuthor("Payilagam");
        document.addCreator("Payilagam Invoice Generator");
        document.addSubject("Course Invoice");
        document.addKeywords("Invoice, Payilagam, Student");

        // Logo
        try {
            Image logo = Image.getInstance(InstituteConfig.LOGO_PATH);
            logo.scaleToFit(100, 50);
            logo.setAlignment(Element.ALIGN_LEFT);
            document.add(logo);
        } catch (Exception e) {
            // ignore if logo fails
        }

        // Institute Info
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph institute = new Paragraph(InstituteConfig.INSTITUTE_NAME, titleFont);
      //  institute.setAlignment(Element.ALIGN_TOP);
        institute.setAlignment(Element.ALIGN_CENTER);
        document.add(institute);

        Paragraph address = new Paragraph(InstituteConfig.ADDRESS_LINE);
        address.setAlignment(Element.ALIGN_CENTER);
        document.add(address);

        Paragraph contact = new Paragraph("Phone: " + InstituteConfig.PHONE + " | Email: " + InstituteConfig.EMAIL);
        contact.setAlignment(Element.ALIGN_CENTER);
        contact.setSpacingAfter(10);
        document.add(contact);

        // Invoice Title
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Paragraph invoiceTitle = new Paragraph("INVOICE", headerFont);
        invoiceTitle.setAlignment(Element.ALIGN_CENTER);
        invoiceTitle.setSpacingAfter(10);
        document.add(invoiceTitle);

        // Info Table
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{3, 7});
        infoTable.setSpacingAfter(10);

        addCell(infoTable, "Invoice Number", headerFont);
        addCell(infoTable, invoice.getInvoiceNumber());

        addCell(infoTable, "Date", headerFont);
        addCell(infoTable, invoice.getDate().format(DateTimeFormatter.ISO_DATE));

        addCell(infoTable, "Student Name", headerFont);
        addCell(infoTable, invoice.getStudentName());

        addCell(infoTable, "Course Name", headerFont);
        addCell(infoTable, invoice.getCourseName());

        addCell(infoTable, "Payment Method", headerFont);
        addCell(infoTable, invoice.getPaymentMethod());

        String formattedStatus = invoice.getStatus().toString().replace("_", " ").toLowerCase();
        formattedStatus = Character.toUpperCase(formattedStatus.charAt(0)) + formattedStatus.substring(1);
        addCell(infoTable, "Status", headerFont);
        addCell(infoTable, formattedStatus);

        document.add(infoTable);

        // Amount Table
        PdfPTable amtTable = new PdfPTable(2);
        amtTable.setWidthPercentage(50);
        amtTable.setWidths(new float[]{5, 3});
        amtTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

        addCell(amtTable, "Amount");
        addCell(amtTable, String.format("%.2f", invoice.getAmount()));

        addCell(amtTable, "GST (" + (int) (InstituteConfig.GST_RATE * 100) + "%)");
        addCell(amtTable, String.format("%.2f", invoice.getTax()));

        addCell(amtTable, "Discount");
        addCell(amtTable, String.format("%.2f", invoice.getDiscount()));

        PdfPCell netLabel = new PdfPCell(new Phrase("Net Amount", headerFont));
        netLabel.setBackgroundColor(BaseColor.LIGHT_GRAY);
        netLabel.setPadding(5);
        amtTable.addCell(netLabel);

        PdfPCell netValue = new PdfPCell(new Phrase(String.format("%.2f", invoice.getNetAmount())));
        netValue.setBackgroundColor(BaseColor.LIGHT_GRAY);
        netValue.setPadding(5);
        amtTable.addCell(netValue);

        document.add(amtTable);

        // Description
        if (invoice.getDescription() != null && !invoice.getDescription().isEmpty()) {
            Paragraph descLabel = new Paragraph("Description:", headerFont);
            descLabel.setSpacingBefore(20);
            document.add(descLabel);

            Paragraph desc = new Paragraph(invoice.getDescription());
            document.add(desc);
        }

        // QR Code
        try {
            String qrText = "Invoice #" + invoice.getInvoiceNumber() + " | " + invoice.getStudentName();
            BufferedImage qrImg = generateQrCode(qrText, 100, 100);
            Image qr = Image.getInstance(qrImg, null);
            qr.setAlignment(Image.ALIGN_LEFT);
            qr.setSpacingBefore(20);
            document.add(qr);
        } catch (Exception e) {
            // ignore if QR fails
        	
        	
        }
     // Signature
        if (invoice.getSignatureUrl() != null) {
            try {
                GeneratorInvoicePdf.addSignatureImage(document, invoice.getSignatureUrl());
            } catch (Exception e) {
                System.out.println("Signature not loaded: " + e.getMessage());
            }
        }

        // Footer Contact Info
        Paragraph footer = new Paragraph("For queries contact: " + InstituteConfig.PHONE + " | " + InstituteConfig.EMAIL);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(30);
        document.add(footer);

        // Timestamp
        Paragraph genInfo = new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        genInfo.setAlignment(Element.ALIGN_CENTER);
        document.add(genInfo);

        // Terms and Conditions
        Paragraph terms = new Paragraph("Terms & Conditions", headerFont);
        terms.setSpacingBefore(20);
        terms.setSpacingAfter(5);
        document.add(terms);

        Paragraph conditions = new Paragraph("1. Fees once paid are non-refundable.\n"
                + "2. Please retain this invoice for future reference.\n"
                + "3. Payilagam is not responsible for any errors post submission.\n"
                + "4. For assistance, contact our support team.");
        document.add(conditions);

        document.close();
        return new ByteArrayInputStream(out.toByteArray());
      //  return GeneratorInvoicePdf.generateInvoicePdf(invoice);
    }

    private void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setPadding(5);
        table.addCell(cell);
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        table.addCell(cell);
    }

    private BufferedImage generateQrCode(String text, int width, int height) throws Exception {
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }
    
    
}