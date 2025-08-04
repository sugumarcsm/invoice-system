package com.payilagam.invoicesystem.service;


import java.io.ByteArrayInputStream;
import java.io.InputStream;

public interface EmailService {

    void sendEmail(String to, String subject, String body);

    void sendInvoiceEmail(String to, String subject, String body, InputStream pdfInputStream, String fileName);

	//void sendInvoiceEmail(String to, String subject, String body, ByteArrayInputStream pdfStream, String fileName);
}
