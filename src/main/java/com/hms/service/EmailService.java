package com.hms.service;

public interface EmailService {
    void sendPasswordResetEmail(String toEmail, String fullName, String resetToken);
    void sendWelcomeEmail(String toEmail, String fullName, String role);
    void sendAppointmentConfirmationEmail(String toEmail, String fullName, String details);
}
