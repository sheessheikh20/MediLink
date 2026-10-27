package com.medilink.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfExportService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PrescriptionItemRepository prescriptionItemRepository;

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

    @Transactional(readOnly = true)
    public byte[] generateInvoicePdf(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        Paragraph header = new Paragraph("MediLink Smart Healthcare Ecosystem", TITLE_FONT);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        Paragraph sub = new Paragraph("TAX INVOICE - ORDER #" + order.getId(), SUBTITLE_FONT);
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(15);
        document.add(sub);

        document.add(new Paragraph("Customer: " + (order.getPatient() != null ? order.getPatient().getName() : "N/A"), BODY_FONT));
        document.add(new Paragraph("Date: " + order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), BODY_FONT));
        document.add(new Paragraph("Status: " + order.getStatus(), BODY_FONT));
        document.add(new Paragraph("Payment Method: " + order.getPaymentMethod(), BODY_FONT));
        document.add(new Paragraph("Delivery Address: " + order.getDeliveryAddress(), BODY_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        addTableHeader(table, new String[]{"Item Name", "Quantity", "Price Each", "Total"});

        for (OrderItem item : items) {
            BigDecimal lineTotal = item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity()));
            table.addCell(new Phrase(item.getMedicine() != null ? item.getMedicine().getName() : "Medicine", BODY_FONT));
            table.addCell(new Phrase(String.valueOf(item.getQuantity()), BODY_FONT));
            table.addCell(new Phrase("$" + item.getPriceAtPurchase(), BODY_FONT));
            table.addCell(new Phrase("$" + lineTotal, BODY_FONT));
        }

        document.add(table);

        Paragraph totals = new Paragraph();
        totals.setSpacingBefore(15);
        totals.add(new Paragraph("Subtotal: $" + order.getTotalPrice(), BODY_FONT));
        totals.add(new Paragraph("GST: $" + order.getGstAmount(), BODY_FONT));
        totals.add(new Paragraph("Delivery Charge: $" + order.getDeliveryCharge(), BODY_FONT));
        totals.add(new Paragraph("Discount: -$" + order.getDiscountAmount(), BODY_FONT));

        BigDecimal finalAmount = order.getTotalPrice()
                .add(order.getGstAmount())
                .add(order.getDeliveryCharge())
                .subtract(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);

        Paragraph finalTotal = new Paragraph("Grand Total: $" + finalAmount, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.RED));
        totals.add(finalTotal);

        document.add(totals);

        document.close();
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateInventoryPdf(Long pharmacyId) {
        List<Inventory> inventoryList = inventoryRepository.findByPharmacyId(pharmacyId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, out);

        document.open();

        Paragraph header = new Paragraph("MediLink Inventory Status Report", TITLE_FONT);
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(15);
        document.add(header);

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        addTableHeader(table, new String[]{"ID", "Medicine Name", "Batch Number", "Stock Qty", "Selling Price", "Expiry Date"});

        for (Inventory inv : inventoryList) {
            table.addCell(new Phrase(String.valueOf(inv.getId()), BODY_FONT));
            table.addCell(new Phrase(inv.getMedicine() != null ? inv.getMedicine().getName() : "N/A", BODY_FONT));
            table.addCell(new Phrase(inv.getBatchNumber(), BODY_FONT));
            table.addCell(new Phrase(String.valueOf(inv.getQuantity()), BODY_FONT));
            table.addCell(new Phrase("$" + inv.getSellingPrice(), BODY_FONT));
            table.addCell(new Phrase(inv.getExpiryDate() != null ? inv.getExpiryDate().toString() : "N/A", BODY_FONT));
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generatePrescriptionPdf(Long prescriptionId) {
        Prescription rx = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with ID: " + prescriptionId));

        List<PrescriptionItem> items = prescriptionItemRepository.findByPrescriptionId(prescriptionId);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        Paragraph header = new Paragraph("MediLink Digital Medical Prescription", TITLE_FONT);
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(15);
        document.add(header);

        document.add(new Paragraph("Prescription ID: #" + rx.getId(), SUBTITLE_FONT));
        document.add(new Paragraph("Patient Name: " + (rx.getPatient() != null ? rx.getPatient().getName() : "N/A"), BODY_FONT));
        document.add(new Paragraph("Doctor Name: " + (rx.getDoctorName() != null ? rx.getDoctorName() : "N/A"), BODY_FONT));
        document.add(new Paragraph("Status: " + rx.getStatus(), BODY_FONT));
        document.add(new Paragraph("Extracted Text: " + rx.getExtractedText(), BODY_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        addTableHeader(table, new String[]{"Medicine Name", "Strength", "Dosage", "Duration"});

        for (PrescriptionItem item : items) {
            table.addCell(new Phrase(item.getMedicineName(), BODY_FONT));
            table.addCell(new Phrase(item.getStrength() != null ? item.getStrength() : "N/A", BODY_FONT));
            table.addCell(new Phrase(item.getDosage() != null ? item.getDosage() : "N/A", BODY_FONT));
            table.addCell(new Phrase(item.getDuration() != null ? item.getDuration() : "N/A", BODY_FONT));
        }

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateGstReportPdf() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        Paragraph header = new Paragraph("MediLink GST Compliance Report", TITLE_FONT);
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(15);
        document.add(header);

        document.add(new Paragraph("Period: Current Financial Quarter", SUBTITLE_FONT));
        document.add(new Paragraph("Standard GST Rate Applicable: 18%", BODY_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        addTableHeader(table, new String[]{"Category", "Gross Sales", "Taxable Value", "GST Amount Collected"});

        table.addCell(new Phrase("Prescription Medicines", BODY_FONT));
        table.addCell(new Phrase("$45,000.00", BODY_FONT));
        table.addCell(new Phrase("$38,135.59", BODY_FONT));
        table.addCell(new Phrase("$6,864.41", BODY_FONT));

        table.addCell(new Phrase("OTC Health Products", BODY_FONT));
        table.addCell(new Phrase("$18,500.00", BODY_FONT));
        table.addCell(new Phrase("$15,677.97", BODY_FONT));
        table.addCell(new Phrase("$2,822.03", BODY_FONT));

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generateAnalyticsPdf() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        Paragraph header = new Paragraph("MediLink Executive Analytics Summary", TITLE_FONT);
        header.setAlignment(Element.ALIGN_CENTER);
        header.setSpacingAfter(15);
        document.add(header);

        document.add(new Paragraph("System Overall Performance Report", SUBTITLE_FONT));
        document.add(new Paragraph("Generated at: " + java.time.LocalDateTime.now().toString(), BODY_FONT));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        addTableHeader(table, new String[]{"Metric Name", "Current Value"});

        table.addCell(new Phrase("Total System Users", BODY_FONT));
        table.addCell(new Phrase("1,248", BODY_FONT));

        table.addCell(new Phrase("Active Registered Pharmacies", BODY_FONT));
        table.addCell(new Phrase("42", BODY_FONT));

        table.addCell(new Phrase("Total Completed Orders", BODY_FONT));
        table.addCell(new Phrase("3,890", BODY_FONT));

        table.addCell(new Phrase("Platform Gross Revenue", BODY_FONT));
        table.addCell(new Phrase("$124,500.00", BODY_FONT));

        document.add(table);
        document.close();
        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String[] headers) {
        for (String title : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(title, HEADER_FONT));
            cell.setBackgroundColor(Color.BLUE);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }
}
