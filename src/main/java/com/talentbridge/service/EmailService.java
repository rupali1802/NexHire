package com.talentbridge.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@nexhire.com}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendApplicationConfirmation(String toEmail, String studentName, String jobTitle, String companyName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Application Received: " + jobTitle + " at " + companyName);
        
        String content = String.format(
            "Hello %s,\n\n" +
            "Congratulations! Your application for the position of '%s' at %s has been successfully received through NexHire.\n\n" +
            "You can track your application status anytime by logging into your dashboard.\n\n" +
            "Best of luck with your application!\n\n" +
            "Team NexHire",
            studentName, jobTitle, companyName
        );
        
        message.setText(content);
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // Log the error but don't fail the application process
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendSimpleMessage(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + toEmail + ": " + e.getMessage());
        }
    }
}
