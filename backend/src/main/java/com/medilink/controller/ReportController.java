package com.medilink.controller;

import com.medilink.service.PdfExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    @Autowired
    private PdfExportService pdfExportService;

    @GetMapping("/invoice/{orderId}")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable Long orderId) {
        byte[] pdf = pdfExportService.generateInvoicePdf(orderId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice_" + orderId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/inventory/{pharmacyId}")
    public ResponseEntity<byte[]> downloadInventoryPdf(@PathVariable Long pharmacyId) {
        byte[] pdf = pdfExportService.generateInventoryPdf(pharmacyId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventory_report_" + pharmacyId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/prescription/{prescriptionId}")
    public ResponseEntity<byte[]> downloadPrescriptionPdf(@PathVariable Long prescriptionId) {
        byte[] pdf = pdfExportService.generatePrescriptionPdf(prescriptionId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=prescription_" + prescriptionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/gst")
    public ResponseEntity<byte[]> downloadGstReportPdf() {
        byte[] pdf = pdfExportService.generateGstReportPdf();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=gst_compliance_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/analytics")
    public ResponseEntity<byte[]> downloadAnalyticsPdf() {
        byte[] pdf = pdfExportService.generateAnalyticsPdf();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=analytics_executive_summary.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
