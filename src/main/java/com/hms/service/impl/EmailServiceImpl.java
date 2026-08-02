package com.hms.service.impl;

import com.hms.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    @Override
    @Async
    public void sendPasswordResetEmail(String toEmail, String fullName, String resetToken) {
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
        String subject = "HMS - Password Reset Request";
        String body = "<p>Hello " + fullName + ",</p>"
                + "<p>We received a request to reset your password. Click the link below to set a new password. "
                + "This link will expire in 30 minutes.</p>"
                + "<p><a href=\"" + resetLink + "\">Reset Password</a></p>"
                + "<p>If you did not request this, please ignore this email.</p>"
                + "<p>&mdash; Hospital Management System</p>";
        send(toEmail, subject, body);
    }

    @Override
    @Async
    public void sendWelcomeEmail(String toEmail, String fullName, String role) {
        String subject = "Welcome to HMS";
        String body = "<p>Hello " + fullName + ",</p>"
                + "<p>Your account has been created successfully as a <b>" + role + "</b>.</p>"
                + "<p>You can now log in and start using the Hospital Management System.</p>"
                + "<p>&mdash; Hospital Management System</p>";
        send(toEmail, subject, body);
    }

    @Override
    @Async
    public void sendAppointmentConfirmationEmail(String toEmail, String fullName, String details) {
        String subject = "HMS - Appointment Confirmation";
        String body = "<p>Hello " + fullName + ",</p>"
                + "<p>Your appointment has been confirmed.</p>"
                + "<p>" + details + "</p>"
                + "<p>&mdash; Hospital Management System</p>";
        send(toEmail, subject, body);
    }

    private void send(String to, String subject, String htmlBody) {
        if (!mailEnabled) {
            log.info("Mail disabled - skipping email to {} with subject '{}'", to, subject);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }
}
