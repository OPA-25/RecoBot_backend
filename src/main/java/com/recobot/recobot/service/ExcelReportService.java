//package com.recobot.recobot.service;
//
//
//
//import com.recobot.recobot.dto.ComparisonResult;
//import org.apache.poi.ss.usermodel.Cell;
//import org.apache.poi.ss.usermodel.CellStyle;
//import org.apache.poi.ss.usermodel.DataFormat;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.util.List;
//
//@Service
//public class ExcelReportService {
//
//    public byte[] generateExcelReport(List<ComparisonResult> results) {
//
//        if (results == null || results.isEmpty()) {
//            throw new RuntimeException("No data available for Excel report");
//        }
//
//        try {
//
//            XSSFWorkbook workbook = new XSSFWorkbook();
//            Sheet sheet = workbook.createSheet("RecoBot Report");
//
//            // Create text style for date columns
//            CellStyle textStyle = workbook.createCellStyle();
//            DataFormat dataFormat = workbook.createDataFormat();
//            textStyle.setDataFormat(dataFormat.getFormat("@"));
//
//            // Header Row
//            Row header = sheet.createRow(0);
//            header.createCell(0).setCellValue("Invoice No");
//            header.createCell(1).setCellValue("Seller Amount");
//            header.createCell(2).setCellValue("Purchaser Amount");
//            header.createCell(3).setCellValue("Seller Date");
//            header.createCell(4).setCellValue("Purchaser Date");
//            header.createCell(5).setCellValue("Status");
//
//            int rowIndex = 1;
//
//            for (ComparisonResult r : results) { 
//
//                if (r == null) {
//                    continue;
//                }
//
//                Row row = sheet.createRow(rowIndex++);
//
//                // Invoice No
//                row.createCell(0).setCellValue(safe(r.getInvoiceNo()));
//
//                // Amounts
//                row.createCell(1).setCellValue(safeDouble(r.getSellerAmount()));
//                row.createCell(2).setCellValue(safeDouble(r.getReceiverAmount()));
//
//                // Seller Date (stored as text)
//                Cell sellerDateCell = row.createCell(3);
//                sellerDateCell.setCellStyle(textStyle);
//                sellerDateCell.setCellValue(safe(r.getSellerDate()));
//
//                // Receiver Date (stored as text)
//                Cell receiverDateCell = row.createCell(4);
//                receiverDateCell.setCellStyle(textStyle);
//                receiverDateCell.setCellValue(safe(r.getReceiverDate()));
//
//                // Status
//                row.createCell(5).setCellValue(safe(r.getStatus()));
//            }
//
//            // Auto-size columns
//            for (int i = 0; i < 6; i++) {
//                sheet.autoSizeColumn(i);
//            }
//
//            ByteArrayOutputStream out = new ByteArrayOutputStream();
//            workbook.write(out);
//            workbook.close();
//
//            return out.toByteArray();
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating Excel report: " + e.getMessage(), e);
//        }
//    }
//
//    // Prevent null String values
//    private String safe(String value) {
//        return value == null ? "" : value;
//    }
//
//    // Prevent null Double values
//    private double safeDouble(Double value) {
//        return value == null ? 0.0 : value;
//    }
//}






package com.recobot.recobot.service;

import com.recobot.recobot.dto.ComparisonResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ExcelReportService {

    public byte[] generateExcelReport(List<ComparisonResult> results) {
        if (results == null || results.isEmpty()) {
            throw new RuntimeException("No data available for Excel report");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("RecoBot Date Summary");

            CellStyle textStyle = workbook.createCellStyle();
            DataFormat dataFormat = workbook.createDataFormat();
            textStyle.setDataFormat(dataFormat.getFormat("@"));

            // Dynamic header arrangement - Grand Total Column Removed
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Seller Invoice");
            header.createCell(1).setCellValue("Purchaser Invoice");
            header.createCell(2).setCellValue("Date");
            header.createCell(3).setCellValue("Seller Amt");
            header.createCell(4).setCellValue("Purchaser Amt");
            header.createCell(5).setCellValue("Difference"); // Shifted from index 6 to 5
            header.createCell(6).setCellValue("Status");     // Shifted from index 7 to 6

            int rowIndex = 1;
            for (ComparisonResult r : results) {
                if (r == null) continue;

                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(safe(r.getSellerInvoice()));
                row.createCell(1).setCellValue(safe(r.getPurchaserInvoice()));
                
                Cell dateCell = row.createCell(2);
                dateCell.setCellStyle(textStyle);
                dateCell.setCellValue(safe(r.getDate()));

                row.createCell(3).setCellValue(r.getSellerAmount());
                row.createCell(4).setCellValue(r.getReceiverAmount());
                
                // Grand Total cell output removed here entirely
                
                // Shifting structural indexes down to realign columns cleanly
                row.createCell(5).setCellValue(r.getDifference()); // Shifted from 6 to 5
                row.createCell(6).setCellValue(safe(r.getStatus()));     // Shifted from 7 to 6
            }

            // Loop adjusted to auto-size exactly 7 active layout columns (0 to 6)
            for (int i = 0; i < 7; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating Excel report: " + e.getMessage(), e);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}