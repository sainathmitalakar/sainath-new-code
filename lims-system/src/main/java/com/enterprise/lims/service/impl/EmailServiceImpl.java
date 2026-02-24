package com.enterprise.lims.service.impl;

import com.enterprise.lims.service.AuditService;
import com.enterprise.lims.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Implementation of EmailService
 * Provides comprehensive email notification functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final AuditService auditService;

    @Value("${spring.mail.username:noreply@lims.enterprise.com}")
    private String fromEmail;

    @Value("${lims.email.enabled:true}")
    private boolean emailEnabled;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private long emailsSent = 0;
    private long emailsFailed = 0;

    @Override
    @Async
    public void sendSimpleEmail(String to, String subject, String text) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to: {}", to);
            return;
        }

        log.info("Sending simple email to: {}", to);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            message.setSentDate(new java.util.Date());

            mailSender.send(message);
            emailsSent++;

            log.info("Email sent successfully to: {}", to);
            auditService.logEmailSent(to, subject, getCurrentUsername());
        } catch (Exception e) {
            emailsFailed++;
            log.error("Error sending email to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to: {}", to);
            return;
        }

        log.info("Sending HTML email to: {}", to);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            helper.setSentDate(new java.util.Date());

            mailSender.send(message);
            emailsSent++;

            log.info("HTML email sent successfully to: {}", to);
            auditService.logEmailSent(to, subject, getCurrentUsername());
        } catch (MessagingException e) {
            emailsFailed++;
            log.error("Error sending HTML email to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendEmailWithAttachment(String to, String subject, String text, String attachmentPath) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to: {}", to);
            return;
        }

        log.info("Sending email with attachment to: {}", to);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text);

            FileSystemResource file = new FileSystemResource(new File(attachmentPath));
            helper.addAttachment(file.getFilename(), file);

            mailSender.send(message);
            emailsSent++;

            log.info("Email with attachment sent successfully to: {}", to);
            auditService.logEmailSent(to, subject, getCurrentUsername());
        } catch (MessagingException e) {
            emailsFailed++;
            log.error("Error sending email with attachment to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendEmailWithAttachments(String to, String subject, String text, List<String> attachmentPaths) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to: {}", to);
            return;
        }

        log.info("Sending email with {} attachments to: {}", attachmentPaths.size(), to);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text);

            for (String attachmentPath : attachmentPaths) {
                FileSystemResource file = new FileSystemResource(new File(attachmentPath));
                helper.addAttachment(file.getFilename(), file);
            }

            mailSender.send(message);
            emailsSent++;

            log.info("Email with attachments sent successfully to: {}", to);
            auditService.logEmailSent(to, subject, getCurrentUsername());
        } catch (MessagingException e) {
            emailsFailed++;
            log.error("Error sending email with attachments to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> templateVariables) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to: {}", to);
            return;
        }

        log.info("Sending template email to: {}", to);

        try {
            Context context = new Context();
            context.setVariables(templateVariables);

            String htmlContent = templateEngine.process(templateName, context);

            sendHtmlEmail(to, subject, htmlContent);
        } catch (Exception e) {
            emailsFailed++;
            log.error("Error sending template email to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendBulkEmail(List<String> recipients, String subject, String text) {
        if (!emailEnabled) {
            log.info("Email disabled in configuration. Would have sent to {} recipients", recipients.size());
            return;
        }

        log.info("Sending bulk email to {} recipients", recipients.size());

        for (String recipient : recipients) {
            sendSimpleEmail(recipient, subject, text);
        }
    }

    @Override
    public void sendReportNotification(String recipientEmail, String patientName, String reportNumber, String reportPath) {
        log.info("Sending report notification for report: {}", reportNumber);

        String subject = "Laboratory Test Report Ready - " + reportNumber;
        String text = String.format(
            "Dear Healthcare Provider,\n\n" +
            "The laboratory test report for patient %s is now available.\n\n" +
            "Report Number: %s\n" +
            "Date: %s\n\n" +
            "The report is attached to this email.\n\n" +
            "Please note: This report contains confidential patient information and should be handled accordingly.\n\n" +
            "Best regards,\n" +
            "LIMS Laboratory Information Management System",
            patientName, reportNumber, LocalDateTime.now()
        );

        sendEmailWithAttachment(recipientEmail, subject, text, reportPath);
    }

    @Override
    public void sendTestCompletionNotification(String recipientEmail, String patientName, String testName, String testCode) {
        log.info("Sending test completion notification for test: {}", testCode);

        String subject = "Laboratory Test Completed - " + testCode;
        String text = String.format(
            "Dear Healthcare Provider,\n\n" +
            "The laboratory test for patient %s has been completed.\n\n" +
            "Test Name: %s\n" +
            "Test Code: %s\n" +
            "Completion Date: %s\n\n" +
            "The report will be generated and sent to you shortly.\n\n" +
            "Best regards,\n" +
            "LIMS Laboratory Information Management System",
            patientName, testName, testCode, LocalDateTime.now()
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendSampleReceivedNotification(String recipientEmail, String patientName, String sampleBarcode, String sampleType) {
        log.info("Sending sample received notification for barcode: {}", sampleBarcode);

        String subject = "Laboratory Sample Received - " + sampleBarcode;
        String text = String.format(
            "Dear Healthcare Provider,\n\n" +
            "The laboratory sample for patient %s has been received.\n\n" +
            "Patient: %s\n" +
            "Sample Barcode: %s\n" +
            "Sample Type: %s\n" +
            "Received Date: %s\n\n" +
            "The sample is now being processed and testing will commence shortly.\n\n" +
            "Best regards,\n" +
            "LIMS Laboratory Information Management System",
            patientName, patientName, sampleBarcode, sampleType, LocalDateTime.now()
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendCriticalResultAlert(String recipientEmail, String patientName, String testName, String resultValue, String referenceRange) {
        log.info("Sending CRITICAL result alert for patient: {}", patientName);

        String subject = "URGENT: Critical Laboratory Result - " + patientName;
        String text = String.format(
            "*** CRITICAL ALERT ***\n\n" +
            "A critical laboratory result has been identified and requires immediate attention.\n\n" +
            "Patient: %s\n" +
            "Test: %s\n" +
            "Result: %s\n" +
            "Reference Range: %s\n" +
            "Date: %s\n\n" +
            "Please review and take appropriate action immediately.\n\n" +
            "This is an automated alert from the LIMS system.",
            patientName, testName, resultValue, referenceRange, LocalDateTime.now()
        );

        // For critical results, send immediately without async
        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendAccountActivationEmail(String recipientEmail, String username, String activationLink) {
        log.info("Sending account activation email to: {}", recipientEmail);

        String subject = "Activate Your LIMS Account";
        String text = String.format(
            "Hello %s,\n\n" +
            "Your LIMS account has been created. Please click the link below to activate your account:\n\n" +
            "%s\n\n" +
            "This link will expire in 24 hours.\n\n" +
            "If you did not request this account, please ignore this email.\n\n" +
            "Best regards,\n" +
            "LIMS Administration Team",
            username, activationLink
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendPasswordResetEmail(String recipientEmail, String username, String resetLink) {
        log.info("Sending password reset email to: {}", recipientEmail);

        String subject = "Reset Your LIMS Password";
        String text = String.format(
            "Hello %s,\n\n" +
            "You have requested to reset your LIMS password. Please click the link below:\n\n" +
            "%s\n\n" +
            "This link will expire in 1 hour.\n\n" +
            "If you did not request this password reset, please ignore this email and contact your administrator.\n\n" +
            "Best regards,\n" +
            "LIMS Administration Team",
            username, resetLink
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendAccountLockedNotification(String recipientEmail, String username) {
        log.info("Sending account locked notification to: {}", recipientEmail);

        String subject = "LIMS Account Locked - Security Alert";
        String text = String.format(
            "Hello %s,\n\n" +
            "Your LIMS account has been locked due to multiple failed login attempts.\n\n" +
            "If this was you, please contact your administrator to unlock your account.\n\n" +
            "If this was not you, please contact your administrator immediately as your account may be compromised.\n\n" +
            "Time: %s\n\n" +
            "Best regards,\n" +
            "LIMS Security Team",
            username, LocalDateTime.now()
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendWelcomeEmail(String recipientEmail, String fullName, String username) {
        log.info("Sending welcome email to: {}", recipientEmail);

        String subject = "Welcome to LIMS";
        String text = String.format(
            "Dear %s,\n\n" +
            "Welcome to the Laboratory Information Management System (LIMS)!\n\n" +
            "Your account has been successfully created:\n" +
            "Username: %s\n\n" +
            "You can now access the system and start managing laboratory operations.\n\n" +
            "If you have any questions, please contact your system administrator.\n\n" +
            "Best regards,\n" +
            "LIMS Administration Team",
            fullName, username
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendAppointmentReminder(String recipientEmail, String patientName, String appointmentDate, String appointmentTime) {
        log.info("Sending appointment reminder to: {}", recipientEmail);

        String subject = "Laboratory Appointment Reminder";
        String text = String.format(
            "Dear %s,\n\n" +
            "This is a reminder of your upcoming laboratory appointment:\n\n" +
            "Date: %s\n" +
            "Time: %s\n\n" +
            "Please arrive 15 minutes early and bring any necessary documentation.\n\n" +
            "If you need to reschedule, please contact us as soon as possible.\n\n" +
            "Best regards,\n" +
            "LIMS Laboratory",
            patientName, appointmentDate, appointmentTime
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendQualityControlFailureNotification(String recipientEmail, String testName, String instrumentName, String failureReason) {
        log.info("Sending quality control failure notification for test: {}", testName);

        String subject = "Quality Control Failure Alert - " + testName;
        String text = String.format(
            "QUALITY CONTROL ALERT\n\n" +
            "A quality control check has failed:\n\n" +
            "Test: %s\n" +
            "Instrument: %s\n" +
            "Failure Reason: %s\n" +
            "Time: %s\n\n" +
            "Please investigate and take corrective action.\n\n" +
            "LIMS Quality Control System",
            testName, instrumentName, failureReason, LocalDateTime.now()
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendSampleExpirationAlert(String recipientEmail, String sampleBarcode, String patientName, String expirationDate) {
        log.info("Sending sample expiration alert for barcode: {}", sampleBarcode);

        String subject = "Sample Expiration Alert - " + sampleBarcode;
        String text = String.format(
            "SAMPLE EXPIRATION ALERT\n\n" +
            "The following sample will expire soon:\n\n" +
            "Sample Barcode: %s\n" +
            "Patient: %s\n" +
            "Expiration Date: %s\n\n" +
            "Please complete all pending tests before the expiration date.\n\n" +
            "LIMS Sample Management System",
            sampleBarcode, patientName, expirationDate
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public void sendOverdueTestNotification(String recipientEmail, String testCode, String patientName, int daysOverdue) {
        log.info("Sending overdue test notification for test: {}", testCode);

        String subject = "Overdue Test Alert - " + testCode;
        String text = String.format(
            "OVERDUE TEST ALERT\n\n" +
            "The following test is overdue:\n\n" +
            "Test Code: %s\n" +
            "Patient: %s\n" +
            "Days Overdue: %d\n\n" +
            "Please complete this test as soon as possible.\n\n" +
            "LIMS Test Management System",
            testCode, patientName, daysOverdue
        );

        sendSimpleEmail(recipientEmail, subject, text);
    }

    @Override
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public Map<String, Object> getEmailStatistics() {
        log.debug("Getting email statistics");

        Map<String, Object> stats = new HashMap<>();
        stats.put("emailsSent", emailsSent);
        stats.put("emailsFailed", emailsFailed);
        stats.put("successRate", emailsSent > 0 ? (emailsSent * 100.0 / (emailsSent + emailsFailed)) : 0);
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    public boolean testEmailConfiguration(String recipientEmail) {
        log.info("Testing email configuration by sending to: {}", recipientEmail);

        try {
            String subject = "LIMS Email Configuration Test";
            String text = "This is a test email to verify that the LIMS email configuration is working correctly.\n\n" +
                "If you received this email, the configuration is successful.\n\n" +
                "Test Time: " + LocalDateTime.now();

            sendSimpleEmail(recipientEmail, subject, text);
            return true;
        } catch (Exception e) {
            log.error("Email configuration test failed: {}", e.getMessage(), e);
            return false;
        }
    }

    // Helper methods

    private String getCurrentUsername() {
        // In a real application, get from SecurityContext
        return "system";
    }
}
