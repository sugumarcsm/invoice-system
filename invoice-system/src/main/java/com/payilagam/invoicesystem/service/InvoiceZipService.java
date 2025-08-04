package com.payilagam.invoicesystem.service;

import com.payilagam.invoicesystem.config.InstituteConfig;
import com.payilagam.invoicesystem.model.Invoice;
import com.payilagam.invoicesystem.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Service to generate a ZIP file containing all invoice PDFs for download.
 */
@Service
public class InvoiceZipService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private InvoicePdfService invoicePdfService;

    /**
     * Writes all invoice PDFs to the given OutputStream as a ZIP.
     * Each PDF includes the signature image.
     *
     * @param outputStream HTTP response output stream
     */
    public void zipAllInvoices(OutputStream outputStream) {
        List<Invoice> allInvoices = invoiceRepository.findAll();
        int success = 0, failed = 0;

        try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {

            for (Invoice invoice : allInvoices) {
                try {
                    invoice.setSignatureUrl(InstituteConfig.SIGNATURE_PATH);
                    ByteArrayInputStream pdf = invoicePdfService.generateInvoicePdf(invoice);

                    String entryName = invoice.getStudentName().replaceAll("\\s+", "_")
                                     + "_" + invoice.getInvoiceNumber() + ".pdf";

                    zos.putNextEntry(new ZipEntry(entryName));
                    zos.write(pdf.readAllBytes());
                    zos.closeEntry();
                    success++;

                } catch (Exception e) {
                    failed++;
                    System.err.println("❌ Skipped invoice: " + invoice.getInvoiceNumber() + " | " + e.getMessage());
                }
            }

            zos.finish();
            System.out.println("✅ ZIP complete: " + success + " invoices | " + failed + " failed");

        } catch (IOException e) {
            throw new RuntimeException("❌ ZIP generation failed: " + e.getMessage(), e);
        }
    }
}