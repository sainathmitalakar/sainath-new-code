package com.enterprise.lims.service;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Service interface for Email operations
 * Handles all business logic related to email notifications and communications
 */
public interface EmailService {

    /**
     * Send simple text email
     *
     * @param to recipient email address
     * @param subject email subject
     * @param text email body text
     */
    void sendSimpleEmail(String to, String subject, String text);

    /**
     * Send HTML email
     *
     * @param to recipient email address
     * @param subject email subject
     * @param htmlContent HTML email content
     */
    void sendHtmlEmail(String to, String subject, String htmlContent);

    /**
     * Send email with attachment
     *
     * @param to recipient email address
     * @param subject email subject
     * @param text email body text
     * @param attachmentPath path to attachment file
     */
    void sendEmailWithAttachment(String to, String subject, String text, String attachmentPath);

    /**
     * Send email with multiple attachments
     *
     * @param to recipient email address
     * @param subject email subject
     * @param text email body text
     * @param attachmentPaths list of attachment file paths
     */
    void sendEmailWithAttachments(String to, String subject, String text, List<String> attachmentPaths);

    /**
     * Send email using template
     *
     * @param to recipient email address
     * @param subject email subject
     * @param templateName template name
     * @param templateVariables map of template variables
     */
    void sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> templateVariables);

    /**
     * Send bulk emails
     *
     * @param recipients list of recipient email addresses
     * @param subject email subject
     * @param text email body text
     */
    void sendBulkEmail(List<String> recipients, String subject, String text);

    /**
     * Send report notification email
     *
     * @param recipientEmail recipient email address
     * @param patientName patient name
     * @param reportNumber report number
     * @param reportPath path to report file
     */
    void sendReportNotification(String recipientEmail, String patientName, String reportNumber, String reportPath);

    /**
     * Send test completion notification
     *
     * @param recipientEmail recipient email address
     * @param patientName patient name
     * @param testName test name
     * @param testCode test code
     */
    void sendTestCompletionNotification(String recipientEmail, String patientName, String testName, String testCode);

    /**
     * Send sample received notification
     *
     * @param recipientEmail recipient email address
     * @param patientName patient name
     * @param sampleBarcode sample barcode
     * @param sampleType sample type
     */
    void sendSampleReceivedNotification(String recipientEmail, String patientName, String sampleBarcode, String sampleType);

    /**
     * Send critical result alert
     *
     * @param recipientEmail recipient email address
     * @param patientName patient name
     * @param testName test name
     * @param resultValue result value
     * @param referenceRange reference range
     */
    void sendCriticalResultAlert(String recipientEmail, String patientName, String testName, String resultValue, String referenceRange);

    /**
     * Send account activation email
     *
     * @param recipientEmail recipient email address
     * @param username username
     * @param activationLink activation link
     */
    void sendAccountActivationEmail(String recipientEmail, String username, String activationLink);

    /**
     * Send password reset email
     *
     * @param recipientEmail recipient email address
     * @param username username
     * @param resetLink password reset link
     */
    void sendPasswordResetEmail(String recipientEmail, String username, String resetLink);

    /**
     * Send account locked notification
     *
     * @param recipientEmail recipient email address
     * @param username username
     */
    void sendAccountLockedNotification(String recipientEmail, String username);

    /**
     * Send welcome email to new user
     *
     * @param recipientEmail recipient email address
     * @param fullName user full name
     * @param username username
     */
    void sendWelcomeEmail(String recipientEmail, String fullName, String username);

    /**
     * Send appointment reminder
     *
     * @param recipientEmail recipient email address
     * @param patientName patient name
     * @param appointmentDate appointment date
     * @param appointmentTime appointment time
     */
    void sendAppointmentReminder(String recipientEmail, String patientName, String appointmentDate, String appointmentTime);

    /**
     * Send quality control failure notification
     *
     * @param recipientEmail recipient email address
     * @param testName test name
     * @param instrumentName instrument name
     * @param failureReason failure reason
     */
    void sendQualityControlFailureNotification(String recipientEmail, String testName, String instrumentName, String failureReason);

    /**
     * Send sample expiration alert
     *
     * @param recipientEmail recipient email address
     * @param sampleBarcode sample barcode
     * @param patientName patient name
     * @param expirationDate expiration date
     */
    void sendSampleExpirationAlert(String recipientEmail, String sampleBarcode, String patientName, String expirationDate);

    /**
     * Send overdue test notification
     *
     * @param recipientEmail recipient email address
     * @param testCode test code
     * @param patientName patient name
     * @param daysOverdue days overdue
     */
    void sendOverdueTestNotification(String recipientEmail, String testCode, String patientName, int daysOverdue);

    /**
     * Validate email address format
     *
     * @param email email address to validate
     * @return true if valid, false otherwise
     */
    boolean isValidEmail(String email);

    /**
     * Get email sending statistics
     *
     * @return map of statistics
     */
    Map<String, Object> getEmailStatistics();

    /**
     * Test email configuration
     *
     * @param recipientEmail test recipient email
     * @return true if test successful, false otherwise
     */
    boolean testEmailConfiguration(String recipientEmail);
}
