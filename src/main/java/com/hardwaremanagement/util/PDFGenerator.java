package com.hardwaremanagement.util;

import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.model.SaleItem;
import com.hardwaremanagement.model.WorkRecord;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
public class PDFGenerator {

    private static final DeviceRgb HEADER_BG = new DeviceRgb(44, 62, 80);
    private static final DeviceRgb HEADER_TEXT = new DeviceRgb(255, 255, 255);
    private static final DeviceRgb STRIPE_BG = new DeviceRgb(236, 240, 241);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_ONLY = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public byte[] generateSalesReceipt(Sale sale) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");
            PdfFont regularFont = PdfFontFactory.createFont("Helvetica");

            // Header
            document.add(new Paragraph("Hardware & Construction Tools")
                    .setFont(boldFont).setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(HEADER_BG));

            document.add(new Paragraph("SALES RECEIPT")
                    .setFont(boldFont).setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10));

            // Receipt details
            document.add(new Paragraph("Receipt #: " + sale.getReceiptNumber())
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Date: " + sale.getSaleDate().format(DATE_FORMAT))
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Staff: " + sale.getStaffUsername())
                    .setFont(regularFont).setFontSize(10));
            if (sale.getCustomerEmail() != null && !sale.getCustomerEmail().isBlank()) {
                document.add(new Paragraph("Customer Email: " + sale.getCustomerEmail())
                        .setFont(regularFont).setFontSize(10));
            }
            document.add(new Paragraph(" "));

            // Items table
            Table table = new Table(UnitValue.createPercentArray(new float[]{4, 1, 2, 2}))
                    .useAllAvailableWidth();

            addHeaderCell(table, "Item", boldFont);
            addHeaderCell(table, "Qty", boldFont);
            addHeaderCell(table, "Unit Price", boldFont);
            addHeaderCell(table, "Line Total", boldFont);

            int row = 0;
            for (SaleItem item : sale.getItems()) {
                DeviceRgb bg = (row % 2 == 0) ? null : STRIPE_BG;
                addCell(table, item.getProductName(), regularFont, bg);
                addCell(table, String.valueOf(item.getQuantity()), regularFont, bg);
                addCell(table, formatMoney(item.getUnitPrice()), regularFont, bg);
                addCell(table, formatMoney(item.getLineTotal()), regularFont, bg);
                row++;
            }

            document.add(table);
            document.add(new Paragraph(" "));

            // Totals
            Table totalsTable = new Table(UnitValue.createPercentArray(new float[]{7, 2}))
                    .useAllAvailableWidth();

            addCell(totalsTable, "Subtotal:", boldFont, null);
            addCell(totalsTable, formatMoney(sale.getSubtotal()), regularFont, null);
            addCell(totalsTable, "Discount:", boldFont, null);
            addCell(totalsTable, sale.getDiscountPercent() + "%", regularFont, null);
            addCell(totalsTable, "Total Amount:", boldFont, null);
            addCell(totalsTable, formatMoney(sale.getTotalAmount()), boldFont, null);
            if (sale.getAmountPaid() != null) {
                addCell(totalsTable, "Amount paid:", boldFont, null);
                addCell(totalsTable, formatMoney(sale.getAmountPaid()), regularFont, null);
                addCell(totalsTable, "Change:", boldFont, null);
                addCell(totalsTable, formatMoney(sale.getChangeGiven()), regularFont, null);
            }

            document.add(totalsTable);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Thank you for your purchase!")
                    .setFont(regularFont).setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setItalic());

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate sales receipt PDF", e);
        }
    }

    public byte[] generatePayslip(Employee employee, List<WorkRecord> workRecords,
                                   Map<String, BigDecimal> breakdown, LocalDate from, LocalDate to) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");
            PdfFont regularFont = PdfFontFactory.createFont("Helvetica");

            BigDecimal baseComp = breakdown.getOrDefault("baseSalary", BigDecimal.ZERO);
            BigDecimal ot = breakdown.getOrDefault("overtimePay", BigDecimal.ZERO);
            BigDecimal dmg = breakdown.getOrDefault("damageDeductions", BigDecimal.ZERO);
            BigDecimal finalSal = breakdown.getOrDefault("finalSalary", BigDecimal.ZERO);

            // Header
            document.add(new Paragraph("Hardware & Construction Tools")
                    .setFont(boldFont).setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(HEADER_BG));

            document.add(new Paragraph("EMPLOYEE PAYSLIP")
                    .setFont(boldFont).setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10));

            // Employee details
            document.add(new Paragraph("Employee: " + employee.getFullName())
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Salary Type: " + employee.getSalaryType().name())
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Period: " + from.format(DATE_ONLY) + " to " + to.format(DATE_ONLY))
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Base Rate: Rs. " + formatMoney(employee.getBaseSalary()))
                    .setFont(regularFont).setFontSize(10));
            if (employee.getOvertimeHourlyRate() != null) {
                document.add(new Paragraph("Overtime hourly rate: Rs. " + formatMoney(employee.getOvertimeHourlyRate()))
                        .setFont(regularFont).setFontSize(10));
            }
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Earnings & deductions")
                    .setFont(boldFont).setFontSize(11));
            document.add(new Paragraph("Base / workload component: Rs. " + formatMoney(baseComp))
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Overtime pay: Rs. " + formatMoney(ot))
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph("Damage deductions: Rs. " + formatMoney(dmg))
                    .setFont(regularFont).setFontSize(10));
            document.add(new Paragraph(" "));

            // Work records table
            if (!workRecords.isEmpty()) {
                Table table = new Table(UnitValue.createPercentArray(new float[]{2, 2, 2, 2, 3}))
                        .useAllAvailableWidth();

                addHeaderCell(table, "Date", boldFont);
                addHeaderCell(table, "Hours", boldFont);
                addHeaderCell(table, "OT hrs", boldFont);
                addHeaderCell(table, "Tasks", boldFont);
                addHeaderCell(table, "Notes", boldFont);

                int row = 0;
                for (WorkRecord record : workRecords) {
                    DeviceRgb bg = (row % 2 == 0) ? null : STRIPE_BG;
                    addCell(table, record.getWorkDate().format(DATE_ONLY), regularFont, bg);
                    addCell(table, record.getHoursWorked() != null ? record.getHoursWorked().toString() : "-", regularFont, bg);
                    addCell(table, record.getOvertimeHours() != null ? record.getOvertimeHours().toString() : "-", regularFont, bg);
                    addCell(table, record.getTasksCompleted() != null ? record.getTasksCompleted().toString() : "-", regularFont, bg);
                    addCell(table, record.getNotes() != null ? record.getNotes() : "-", regularFont, bg);
                    row++;
                }

                document.add(table);
                document.add(new Paragraph(" "));
            }

            document.add(new Paragraph("Final salary (base + OT − damages): Rs. " + formatMoney(finalSal))
                    .setFont(boldFont).setFontSize(14)
                    .setTextAlignment(TextAlignment.RIGHT));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DATE_FORMAT))
                    .setFont(regularFont).setFontSize(8)
                    .setTextAlignment(TextAlignment.RIGHT));

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate payslip PDF", e);
        }
    }

    private void addHeaderCell(Table table, String text, PdfFont font) {
        table.addHeaderCell(new Cell()
                .add(new Paragraph(text).setFont(font).setFontColor(HEADER_TEXT).setFontSize(10))
                .setBackgroundColor(HEADER_BG)
                .setPadding(5));
    }

    private void addCell(Table table, String text, PdfFont font, DeviceRgb bgColor) {
        Cell cell = new Cell()
                .add(new Paragraph(text != null ? text : "").setFont(font).setFontSize(9))
                .setPadding(4);
        if (bgColor != null) {
            cell.setBackgroundColor(bgColor);
        }
        table.addCell(cell);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "0.00";
        return String.format("%,.2f", amount);
    }
}
