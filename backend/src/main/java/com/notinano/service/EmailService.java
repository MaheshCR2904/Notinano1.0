package com.notinano.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Send an email notification.
     * Currently uses Spring's JavaMailSender.
     * Replace with SendGrid/AWS SES for production.
     *
     * @return true if sent successfully
     */
    public boolean sendEmail(String toEmail, String subject, String body) {
        try {
            // For mock mode: just log the email
            log.info("📧 EMAIL NOTIFICATION");
            log.info("   To: {}", toEmail);
            log.info("   Subject: {}", subject);
            log.info("   Body: {}", body);

            // Uncomment below for real email sending:
            /*
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            */

            log.info("   Status: SENT (mock mode)");
            return true;
        } catch (Exception e) {
            log.error("   Failed to send email to {}: {}", toEmail, e.getMessage());
            return false;
        }
    }
}
