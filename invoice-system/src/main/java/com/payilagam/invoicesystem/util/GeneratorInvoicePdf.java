package com.payilagam.invoicesystem.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.config.InstituteConfig;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Utility class to generate professional PDF invoices using iText and ZXing.
 */
public class GeneratorInvoicePdf {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMMM yyyy");

	public static ByteArrayInputStream generateInvoicePdf(Invoice invoice) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new PdfFooterHelper()); // Optional footer
            document.open();

            addWatermark(writer);
            addLogo(document);
            addTitle(document, "INVOICE");
            addInstituteDetails(document);

            document.add(Chunk.NEWLINE);

            addInvoiceDetailsTable(document, invoice);
            document.add(Chunk.NEWLINE);

            addQRCode(document, invoice);
            addSignatureImage(document, invoice.getSignatureUrl());
            document.add(Chunk.NEWLINE);

            addGstNumber(document);
            addTerms(document);

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("PDF generation failed: " + e.getMessage());
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private static void addWatermark(PdfWriter writer) {
        try {
            Image watermark = Image.getInstance(InstituteConfig.LOGO_PATH);
            watermark.setAbsolutePosition(200, 400);
            watermark.setTransparency(new int[]{0x0F, 0x10});
            writer.getDirectContentUnder().addImage(watermark);
        } catch (Exception e) {
            System.out.println("Watermark not loaded: " + e.getMessage());
        }
    }

    private static void addLogo(Document document) {
        try {
            Image logo = Image.getInstance(InstituteConfig.LOGO_PATH);
            logo.scaleToFit(80, 80);
            logo.setAlignment(Image.ALIGN_LEFT);
            document.add(logo);
        } catch (Exception e) {
            System.out.println("Logo not loaded: " + e.getMessage());
        }
    }

    private static void addTitle(Document document, String titleText) throws DocumentException {
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        Paragraph title = new Paragraph(titleText, titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(5f);
        document.add(title);
        document.add(new LineSeparator());
    }

    private static void addInstituteDetails(Document document) throws DocumentException {
        Font infoFont = new Font(Font.FontFamily.HELVETICA, 10);
        Paragraph info = new Paragraph(
                InstituteConfig.INSTITUTE_NAME + "\n" +
                        InstituteConfig.ADDRESS_LINE + "\nPhone: " + InstituteConfig.PHONE +
                        "\nEmail: " + InstituteConfig.EMAIL,
                infoFont);
        info.setAlignment(Element.ALIGN_RIGHT);
        document.add(info);
    }

    private static void addInvoiceDetailsTable(Document document, Invoice invoice) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        table.addCell(getCell("Invoice No:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell(invoice.getInvoiceNumber(), PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Date:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell(invoice.getDate() != null ? invoice.getDate().format(DATE_FORMAT) : "N/A", PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Student Name:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell(invoice.getStudentName(), PdfPCell.ALIGN_LEFT));

       table.addCell(getCell("Course:", PdfPCell.ALIGN_LEFT));
       table.addCell(getCell(invoice.getCourse() != null ? invoice.getCourse().getTitle() : "N/A", PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Base Amount:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell("₹ " + String.format("%.2f", invoice.getAmount()), PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("GST (18%):", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell("₹ " + String.format("%.2f", invoice.getTax()), PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Total (Incl. GST):", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell("₹ " + String.format("%.2f", invoice.getNetAmount()), PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Payment Method:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell(invoice.getPaymentMethod(), PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Status:", PdfPCell.ALIGN_LEFT));
        String statusDisplay = switch (invoice.getStatus()) {
            case PAID -> "Paid";
            case UNPAID -> "Unpaid";
            case PARTIALLY_PAID -> "Partially Paid";
            default -> "N/A";
        };
        table.addCell(getCell(statusDisplay, PdfPCell.ALIGN_LEFT));

        table.addCell(getCell("Created By:", PdfPCell.ALIGN_LEFT));
        table.addCell(getCell(invoice.getCreatedBy(), PdfPCell.ALIGN_LEFT));

        document.add(table);
    }

    private static void addQRCode(Document document, Invoice invoice) {
        try {
            String qrData = "Invoice No: " + invoice.getInvoiceNumber() +
                    "\nStudent: " + invoice.getStudentName() +
                    "\nCourse: " + (invoice.getCourse() != null ? invoice.getCourse().getTitle() : "N/A") +
                    "\nTotal: ₹" + String.format("%.2f", invoice.getNetAmount());

            Image qrImage = generateQRCodeImage(qrData);
            qrImage.scaleToFit(100, 100);
            qrImage.setAlignment(Image.ALIGN_CENTER);
            document.add(qrImage);
            document.add(Chunk.NEWLINE);
        } catch (Exception e) {
            System.out.println("QR Code generation failed: " + e.getMessage());
        }
    }
    public static void addSignatureImage(Document document, String signaturePath) {
        if (signaturePath != null) {
            try {
                Image sign = Image.getInstance(
                    GeneratorInvoicePdf.class.getClassLoader().getResource(signaturePath)
                );
                sign.scaleToFit(200, 60);
                sign.setAlignment(Image.ALIGN_RIGHT);
                sign.setSpacingBefore(40);
                document.add(sign);

                Paragraph signLabel = new Paragraph("Authorized Signature", new Font(Font.FontFamily.HELVETICA, 10));
                signLabel.setAlignment(Element.ALIGN_RIGHT);
                document.add(signLabel);

            } catch (Exception e) {
                System.out.println("Signature not loaded: " + e.getMessage());
            }
        }
    }


    private static void addGstNumber(Document document) throws DocumentException {
        PdfPTable gstTable = new PdfPTable(2);
        gstTable.setWidthPercentage(100);
        gstTable.addCell(getCell("GST Number:", PdfPCell.ALIGN_LEFT));
        gstTable.addCell(getCell(InstituteConfig.GST_NUMBER, PdfPCell.ALIGN_LEFT));
        document.add(gstTable);
    }

    private static void addTerms(Document document) throws DocumentException {
        Paragraph terms = new Paragraph("Terms & Conditions:\n" +
                "1. Payment due within 15 days.\n" +
                "2. No refunds once course starts.\n" +
                "3. Contact support for any issues.",
                new Font(Font.FontFamily.HELVETICA, 9,  Font.ITALIC));
        terms.setSpacingBefore(20f);
        document.add(terms);
    }

    private static PdfPCell getCell(String text, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    private static Image generateQRCodeImage(String data) throws WriterException, IOException, BadElementException {
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(data, BarcodeFormat.QR_CODE, 200, 200);
        ByteArrayOutputStream pngOut = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOut);
        return Image.getInstance(pngOut.toByteArray());
    }
}