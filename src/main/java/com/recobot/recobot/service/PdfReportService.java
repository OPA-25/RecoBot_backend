package com.recobot.recobot.service;



import com.recobot.recobot.dto.ComparisonResult;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfReportService {

    public byte[] generatePdf(List<ComparisonResult> results) {

        if (results == null || results.isEmpty()) {
            throw new RuntimeException("No data available for PDF report");
        }

        try {

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Title
            document.add(new Paragraph("RecoBot Reconciliation Report")
                    .setBold()
                    .setFontSize(14));

            document.add(new Paragraph("\n"));

            // ✅ Table with 6 columns
            float[] columnWidths = {120F, 90F, 90F, 110F, 110F, 90F};
            Table table = new Table(columnWidths);

            // =========================
            // HEADER ROW
            // =========================
            table.addHeaderCell(new Cell().add(new Paragraph("Invoice No").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Seller Amt").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Amt").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Seller Date").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Date").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Status").setBold()));

            // =========================
            // DATA ROWS
            // =========================
            for (ComparisonResult r : results) {

                if (r == null) continue;

                table.addCell(safe(r.getInvoiceNo()));
                table.addCell(String.valueOf(r.getSellerAmount()));
                table.addCell(String.valueOf(r.getReceiverAmount()));
                table.addCell(safe(r.getSellerDate()));
                table.addCell(safe(r.getReceiverDate()));
                table.addCell(safe(r.getStatus()));
            }

            document.add(table);

            document.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF report: " + e.getMessage(), e);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
