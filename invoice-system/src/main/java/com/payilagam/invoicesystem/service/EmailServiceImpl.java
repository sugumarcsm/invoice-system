package com.payilagam.invoicesystem.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    //  1. Send simple text email
    @Override
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);

            helper.setTo(to);//techsri12@gmail.com
            helper.setFrom("rsugu2004@gmail.com", "Payilagam Institute"); // ✅ Sender
            helper.setSubject(subject);
            helper.setText(body, false); // false = plain text

            mailSender.send(message);
            System.out.println(" Simple email sent to: " + to);
        } catch (MessagingException e) {
            System.err.println("❌ Simple email failed: " + e.getMessage());
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
        	   System.err.println("❌ Invalid encoding for sender name: " + e.getMessage());
			//e.printStackTrace();
		}
    }

    //  2. Send invoice email with PDF
    @Override
    public void sendInvoiceEmail(String to, String subject, String body, InputStream pdfInputStream, String fileName) {
        try {
            // Convert to byte[] so we can reuse it
            byte[] pdfBytes = pdfInputStream.readAllBytes();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(to);
            helper.setFrom("rsugu2004@gmail.com", "Payilagam Institute");
            helper.setSubject(subject);
            helper.setText(body, true); // true = HTML

            InputStreamSource attachment = () -> new ByteArrayInputStream(pdfBytes);
            helper.addAttachment(fileName, attachment);

            mailSender.send(message);
            
            System.out.println("✅ PDF invoice email sent to: " + to);
        } catch (MessagingException | IOException e) {
            System.err.println("❌ PDF email failed: " + e.getMessage());
        }
    }
}
