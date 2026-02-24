package com.enterprise.lims.service;

import com.enterprise.lims.entity.Report;
import com.enterprise.lims.entity.Test;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * Service interface for PDF Report generation
 * Handles all business logic related to PDF report creation and formatting
 */
public interface PdfReportService {

    /**
     * Generate PDF report for a test
     *
     * @param testUuid the test UUID
     * @return byte array of PDF content
     */
    byte[] generateTestReport(String testUuid);

    /**
     * Generate PDF report for multiple tests (consolidated report)
     *
     * @param testUuids list of test UUIDs
     * @return byte array of PDF content
     */
    byte[] generateConsolidatedReport(List<String> testUuids);

    /**
     * Generate patient history report
     *
     * @param patientUuid the patient UUID
     * @param startDate start date for history
     * @param endDate end date for history
     * @return byte array of PDF content
     */
    byte[] generatePatientHistoryReport(String patientUuid, String startDate, String endDate);

    /**
     * Generate sample tracking report
     *
     * @param sampleUuid the sample UUID
     * @return byte array of PDF content
     */
    byte[] generateSampleTrackingReport(String sampleUuid);

    /**
     * Generate quality control report
     *
     * @param startDate start date
     * @param endDate end date
     * @param testTypeUuid optional test type UUID filter
     * @return byte array of PDF content
     */
    byte[] generateQualityControlReport(String startDate, String endDate, String testTypeUuid);

    /**
     * Generate laboratory statistics report
     *
     * @param startDate start date
     * @param endDate end date
     * @return byte array of PDF content
     */
    byte[] generateStatisticsReport(String startDate, String endDate);

    /**
     * Generate custom report from template
     *
     * @param templateName template name
     * @param data map of data to populate template
     * @return byte array of PDF content
     */
    byte[] generateCustomReport(String templateName, Map<String, Object> data);

    /**
     * Generate report with custom header
     *
     * @param testUuid the test UUID
     * @param headerLogoPath path to header logo
     * @param headerText custom header text
     * @return byte array of PDF content
     */
    byte[] generateReportWithCustomHeader(String testUuid, String headerLogoPath, String headerText);

    /**
     * Generate report with watermark
     *
     * @param testUuid the test UUID
     * @param watermarkText watermark text (e.g., "DRAFT", "CONFIDENTIAL")
     * @return byte array of PDF content
     */
    byte[] generateReportWithWatermark(String testUuid, String watermarkText);

    /**
     * Generate report and save to file
     *
     * @param testUuid the test UUID
     * @param outputPath output file path
     * @return path to saved file
     */
    String generateAndSaveReport(String testUuid, String outputPath);

    /**
     * Generate report and stream to output
     *
     * @param testUuid the test UUID
     * @param outputStream output stream to write to
     */
    void generateReportToStream(String testUuid, OutputStream outputStream);

    /**
     * Generate barcode for sample
     *
     * @param barcodeValue barcode value
     * @param outputPath output file path
     * @return path to saved barcode image
     */
    String generateBarcode(String barcodeValue, String outputPath);

    /**
     * Generate QR code for report
     *
     * @param reportUuid the report UUID
     * @param reportUrl report access URL
     * @return byte array of QR code image
     */
    byte[] generateReportQRCode(String reportUuid, String reportUrl);

    /**
     * Add digital signature to report
     *
     * @param reportContent report PDF content
     * @param certificatePath path to digital certificate
     * @param password certificate password
     * @return byte array of signed PDF content
     */
    byte[] addDigitalSignature(byte[] reportContent, String certificatePath, String password);

    /**
     * Merge multiple PDF reports
     *
     * @param reportContents list of report PDF contents
     * @return byte array of merged PDF content
     */
    byte[] mergeReports(List<byte[]> reportContents);

    /**
     * Split report into multiple pages
     *
     * @param reportContent report PDF content
     * @param pageRanges list of page ranges (e.g., "1-3", "5", "7-9")
     * @return list of split PDF contents
     */
    List<byte[]> splitReport(byte[] reportContent, List<String> pageRanges);

    /**
     * Compress PDF report
     *
     * @param reportContent report PDF content
     * @return byte array of compressed PDF content
     */
    byte[] compressReport(byte[] reportContent);

    /**
     * Convert report to PDF/A format (archival)
     *
     * @param reportContent report PDF content
     * @return byte array of PDF/A content
     */
    byte[] convertToPdfA(byte[] reportContent);

    /**
     * Add page numbers to report
     *
     * @param reportContent report PDF content
     * @param format page number format (e.g., "Page {0} of {1}")
     * @return byte array of PDF content with page numbers
     */
    byte[] addPageNumbers(byte[] reportContent, String format);

    /**
     * Add header and footer to report
     *
     * @param reportContent report PDF content
     * @param headerText header text
     * @param footerText footer text
     * @return byte array of PDF content with header/footer
     */
    byte[] addHeaderFooter(byte[] reportContent, String headerText, String footerText);

    /**
     * Validate PDF report
     *
     * @param reportContent report PDF content
     * @return true if valid, false otherwise
     */
    boolean validateReport(byte[] reportContent);

    /**
     * Get report metadata
     *
     * @param reportContent report PDF content
     * @return map of metadata
     */
    Map<String, Object> getReportMetadata(byte[] reportContent);

    /**
     * Extract text from PDF report
     *
     * @param reportContent report PDF content
     * @return extracted text
     */
    String extractTextFromReport(byte[] reportContent);

    /**
     * Get number of pages in report
     *
     * @param reportContent report PDF content
     * @return number of pages
     */
    int getPageCount(byte[] reportContent);

    /**
     * Generate preview image of report first page
     *
     * @param reportContent report PDF content
     * @param dpi resolution in DPI
     * @return byte array of preview image
     */
    byte[] generateReportPreview(byte[] reportContent, int dpi);
}
