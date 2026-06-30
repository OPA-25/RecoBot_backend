//package com.recobot.recobot.service;
//
//
//
//import com.recobot.recobot.dto.ComparisonResult;
//import com.itextpdf.kernel.pdf.PdfDocument;
//import com.itextpdf.kernel.pdf.PdfWriter;
//import com.itextpdf.layout.Document;
//import com.itextpdf.layout.element.Cell;
//import com.itextpdf.layout.element.Paragraph;
//import com.itextpdf.layout.element.Table;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.util.List;
//
//@Service
//public class PdfReportService {
//
//    public byte[] generatePdf(List<ComparisonResult> results) {
//
//        if (results == null || results.isEmpty()) {
//            throw new RuntimeException("No data available for PDF report");
//        }
//
//        try {
//
//            ByteArrayOutputStream out = new ByteArrayOutputStream();
//
//            PdfWriter writer = new PdfWriter(out);
//            PdfDocument pdf = new PdfDocument(writer);
//            Document document = new Document(pdf);
//
//            // Title
//            document.add(new Paragraph("RecoBot Reconciliation Report")
//                    .setBold()
//                    .setFontSize(14));
//
//            document.add(new Paragraph("\n"));
//
//            // ✅ Table with 6 columns
//            float[] columnWidths = {120F, 90F, 90F, 110F, 110F, 90F};
//            Table table = new Table(columnWidths);
//
//            // =========================
//            // HEADER ROW
//            // =========================
//            table.addHeaderCell(new Cell().add(new Paragraph("Invoice No").setBold()));
//            table.addHeaderCell(new Cell().add(new Paragraph("Seller Amt").setBold()));
//            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Amt").setBold()));
//            table.addHeaderCell(new Cell().add(new Paragraph("Seller Date").setBold()));
//            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Date").setBold()));
//            table.addHeaderCell(new Cell().add(new Paragraph("Status").setBold()));
//
//            // =========================
//            // DATA ROWS
//            // =========================
//            for (ComparisonResult r : results) {
//
//                if (r == null) continue;
//
//                table.addCell(safe(r.getInvoiceNo()));
//                table.addCell(String.valueOf(r.getSellerAmount()));
//                table.addCell(String.valueOf(r.getReceiverAmount()));
//                table.addCell(safe(r.getSellerDate()));
//                table.addCell(safe(r.getReceiverDate()));
//                table.addCell(safe(r.getStatus()));
//            }
//
//            document.add(table);
//
//            document.close();
//
//            return out.toByteArray();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating PDF report: " + e.getMessage(), e);
//        }
//    }
//
//    private String safe(String value) {
//        return value == null ? "" : value;
//    }
//}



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

            document.add(new Paragraph("RecoBot Date-Wise Reconciliation Report")
                    .setBold()
                    .setFontSize(14));
            document.add(new Paragraph("\n"));

            // Grand Total width removed (reduced from 8 layout width parameters to 7)
            float[] columnWidths = {100F, 100F, 70F, 70F, 70F, 70F, 100F};
            Table table = new Table(columnWidths);

            table.addHeaderCell(new Cell().add(new Paragraph("Seller Invoice").setBold().setFontSize(10)));
            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Invoice").setBold().setFontSize(10)));
            table.addHeaderCell(new Cell().add(new Paragraph("Date").setBold().setFontSize(10)));
            table.addHeaderCell(new Cell().add(new Paragraph("Seller Amt").setBold().setFontSize(10)));
            table.addHeaderCell(new Cell().add(new Paragraph("Purchaser Amt").setBold().setFontSize(10)));
            // Grand Total header removed here
            table.addHeaderCell(new Cell().add(new Paragraph("Difference").setBold().setFontSize(10)));
            table.addHeaderCell(new Cell().add(new Paragraph("Status").setBold().setFontSize(10)));

            for (ComparisonResult r : results) {
                if (r == null) continue;

                table.addCell(new Cell().add(new Paragraph(safe(r.getSellerInvoice())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(safe(r.getPurchaserInvoice())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(safe(r.getDate())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getSellerAmount())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getReceiverAmount())).setFontSize(9)));
                // Grand Total loop cell removed here
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getDifference())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(safe(r.getStatus())).setFontSize(9)));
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