//package com.recobot.recobot.service;
//
//
//
//import com.recobot.recobot.dto.InvoiceRecord;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import org.apache.pdfbox.pdmodel.PDDocument;
//import org.apache.pdfbox.text.PDFTextStripper;
//
//import java.io.InputStream;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.Iterator;
//import java.util.List;
//
//@Service
//public class FileParserService {
//
//    public List<InvoiceRecord> parseFile(MultipartFile file) {
//        List<InvoiceRecord> records = new ArrayList<>();
//        try {
//            String fileName = file.getOriginalFilename();
//            if (fileName == null) {
//                throw new RuntimeException("Invalid file");
//            }
//            fileName = fileName.toLowerCase();
//
//            if (fileName.endsWith(".csv")) {
//                records = parseCSV(file);
//            } else if (fileName.endsWith(".pdf")) {
//                records = parsePDF(file);
//            } else {
//                records = parseExcel(file);
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Error parsing file: " + e.getMessage());
//        }
//        return records;
//    }
//
//    // =========================
//    // EXCEL PARSER (.xlsx) - FIXED MAPPING
//    // =========================
//    private List<InvoiceRecord> parseExcel(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        Workbook workbook = new XSSFWorkbook(is);
//        Sheet sheet = workbook.getSheetAt(0);
//        Iterator<Row> rows = sheet.iterator();
//
//        boolean firstRow = true;
//        while (rows.hasNext()) {
//            Row row = rows.next();
//            if (firstRow) {
//                firstRow = false;
//                continue;
//            }
//
//            if (row == null || row.getCell(0) == null) continue;
//
//            // ✅ FIXED: Column 0 is DATE, Column 1 is INVOICE/BILL NO
//            String date = getCellValueAsDate(row.getCell(0));
//            String invoiceNo = getCellValueAsString(row.getCell(1));
//            double amount = getCellValueAsDouble(row.getCell(2));
//
//            if (invoiceNo.equalsIgnoreCase("total") || date.equalsIgnoreCase("total")) {
//                continue;
//            }
//
//            list.add(new InvoiceRecord(invoiceNo, date, amount));
//        }
//        workbook.close();
//        return list;
//    }
//
//    // =========================
//    // CSV PARSER - FIXED MAPPING
//    // =========================
//    private List<InvoiceRecord> parseCSV(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        String content = new String(is.readAllBytes());
//        String[] lines = content.split("\n");
//
//        for (int i = 1; i < lines.length; i++) {
//            String line = lines[i].trim();
//            if (line.isEmpty()) continue;
//            String[] data = line.split(",");
//
//            if (data.length >= 3) {
//                try {
//                    // ✅ FIXED: Index 0 is DATE, Index 1 is INVOICE/BILL NO
//                    String date = data[0].trim();
//                    String invoiceNo = data[1].trim();
//                    double amount = Double.parseDouble(data[2].trim());
//
//                    if (invoiceNo.equalsIgnoreCase("total")) {
//                        continue;
//                    }
//
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    // =========================
//    // PDF PARSER - FIXED MAPPING
//    // =========================
//    private List<InvoiceRecord> parsePDF(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        PDDocument document = PDDocument.load(file.getInputStream());
//        PDFTextStripper stripper = new PDFTextStripper();
//        String text = stripper.getText(document);
//        document.close();
//        String[] lines = text.split("\n");
//
//        for (String line : lines) {
//            line = line.trim();
//            if (line.isEmpty()) continue;
//            String[] data = line.split("\\s+");
//
//            if (data.length >= 3) {
//                try {
//                    // ✅ FIXED: Index 0 is DATE, Index 1 is INVOICE/BILL NO
//                    String date = data[0];
//                    String invoiceNo = data[1];
//                    double amount = Double.parseDouble(data[2]);
//
//                    if (invoiceNo.equalsIgnoreCase("total")) {
//                        continue;
//                    }
//
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    private String getCellValueAsString(Cell cell) {
//        if (cell == null) return "";
//        switch (cell.getCellType()) {
//            case STRING:
//                return cell.getStringCellValue().trim();
//            case NUMERIC:
//                return String.valueOf((long) cell.getNumericCellValue());
//            case BOOLEAN:
//                return String.valueOf(cell.getBooleanCellValue());
//            case FORMULA:
//                return cell.getCellFormula();
//            default:
//                return "";
//        }
//    }
//
//    private String getCellValueAsDate(Cell cell) {
//        if (cell == null) return "";
//        try {
//            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
//
//            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
//                Date date = cell.getDateCellValue();
//                return sdf.format(date);
//            }
//            if (cell.getCellType() == CellType.STRING) {
//                return cell.getStringCellValue().trim();
//            }
//            if (cell.getCellType() == CellType.NUMERIC) {
//                double numericValue = cell.getNumericCellValue();
//                if (DateUtil.isValidExcelDate(numericValue)) {
//                    Date date = DateUtil.getJavaDate(numericValue);
//                    return sdf.format(date);
//                }
//                return String.valueOf((long) numericValue);
//            }
//        } catch (Exception e) {
//            return "";
//        }
//        return "";
//    }
//
//    private double getCellValueAsDouble(Cell cell) {
//        if (cell == null) return 0;
//        try {
//            switch (cell.getCellType()) {
//                case NUMERIC:
//                    return cell.getNumericCellValue();
//                case STRING:
//                    return Double.parseDouble(cell.getStringCellValue().trim());
//                default:
//                    return 0;
//            }
//        } catch (Exception e) {
//            return 0;
//        }
//    }
//}




//
//
//package com.recobot.recobot.service;
//
//import com.recobot.recobot.dto.InvoiceRecord;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//import org.apache.pdfbox.pdmodel.PDDocument;
//import org.apache.pdfbox.text.PDFTextStripper;
//
//import java.io.InputStream;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.Iterator;
//import java.util.List;
//
//@Service
//public class FileParserService {
//
//    public List<InvoiceRecord> parseFile(MultipartFile file) {
//        List<InvoiceRecord> records = new ArrayList<>();
//        try {
//            String fileName = file.getOriginalFilename();
//            if (fileName == null) {
//                throw new RuntimeException("Invalid file");
//            }
//            fileName = fileName.toLowerCase();
//
//            if (fileName.endsWith(".csv")) {
//                records = parseCSV(file);
//            } else if (fileName.endsWith(".pdf")) {
//                records = parsePDF(file);
//            } else {
//                records = parseExcel(file);
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Error parsing file: " + e.getMessage());
//        }
//        return records;
//    }
//
//    // =========================
//    // EXCEL PARSER (.xlsx) - FIX MAPPING INDEXES
//    // =========================
//    private List<InvoiceRecord> parseExcel(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        Workbook workbook = new XSSFWorkbook(is);
//        Sheet sheet = workbook.getSheetAt(0);
//        Iterator<Row> rows = sheet.iterator();
//
//        boolean firstRow = true;
//        while (rows.hasNext()) {
//            Row row = rows.next();
//            if (firstRow) {
//                firstRow = false;
//                continue;
//            }
//
//            if (row == null || row.getCell(0) == null) continue;
//
//            // 🛠️ FIXED INDEXES BASED ON RECOBOT EXCEL SHEET LAYOUT
//            String date = getCellValueAsDate(row.getCell(0));       // Column 0: Posting Date
//            String invoiceNo = getCellValueAsString(row.getCell(2)); // Column 2: Origin No.
//            double amount = getCellValueAsDouble(row.getCell(5));    // Column 5: C/D (LC) Amount
//
//            if (invoiceNo.equalsIgnoreCase("total") || date.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                continue;
//            }
//
//            list.add(new InvoiceRecord(invoiceNo, date, amount));
//        }
//        workbook.close();
//        return list;
//    }
//
//    // =========================
//    // CSV PARSER - FIX MAPPING INDEXES
//    // =========================
//    private List<InvoiceRecord> parseCSV(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        String content = new String(is.readAllBytes());
//        String[] lines = content.split("\n");
//
//        for (int i = 1; i < lines.length; i++) {
//            String line = lines[i].trim();
//            if (line.isEmpty()) continue;
//            
//            // Clean values from common CSV quoting behaviors
//            String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
//
//            if (data.length >= 6) {
//                try {
//                    // 🛠️ FIXED INDEXES BASED ON RECOBOT CSV LAYOUT
//                    String date = data[0].replace("\"", "").trim();
//                    String invoiceNo = data[2].replace("\"", "").trim();
//                    
//                    // Strip currency characters like "INR" or quotes before parsing double values
//                    String cleanAmount = data[5].replace("\"", "").replace("INR", "").replace(",", "").trim();
//                    double amount = Double.parseDouble(cleanAmount);
//
//                    if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                        continue;
//                    }
//
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    // =========================
//    // PDF PARSER - FIX MAPPING INDEXES
//    // =========================
//    private List<InvoiceRecord> parsePDF(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        PDDocument document = PDDocument.load(file.getInputStream());
//        PDFTextStripper stripper = new PDFTextStripper();
//        String text = stripper.getText(document);
//        document.close();
//        String[] lines = text.split("\n");
//
//        for (String line : lines) {
//            line = line.trim();
//            if (line.isEmpty()) continue;
//            String[] data = line.split("\\s+");
//
//            if (data.length >= 6) {
//                try {
//                    // 🛠️ FIXED INDEXES BASED ON RECOBOT PDF TEXT STREAM LAYOUT
//                    String date = data[0];
//                    String invoiceNo = data[2];
//                    
//                    String cleanAmount = data[data.length - 1].replace("INR", "").replace(",", "").trim();
//                    double amount = Double.parseDouble(cleanAmount);
//
//                    if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                        continue;
//                    }
//
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    private String getCellValueAsString(Cell cell) {
//        if (cell == null) return "";
//        switch (cell.getCellType()) {
//            case STRING:
//                return cell.getStringCellValue().trim();
//            case NUMERIC:
//                return String.valueOf((long) cell.getNumericCellValue());
//            case BOOLEAN:
//                return String.valueOf(cell.getBooleanCellValue());
//            case FORMULA:
//                try {
//                    return cell.getStringCellValue().trim();
//                } catch (Exception e) {
//                    return String.valueOf((long) cell.getNumericCellValue());
//                }
//            default:
//                return "";
//        }
//    }
//
//    private String getCellValueAsDate(Cell cell) {
//        if (cell == null) return "";
//        try {
//            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
//
//            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
//                Date date = cell.getDateCellValue();
//                return sdf.format(date);
//            }
//            if (cell.getCellType() == CellType.STRING) {
//                return cell.getStringCellValue().trim();
//            }
//            if (cell.getCellType() == CellType.NUMERIC) {
//                double numericValue = cell.getNumericCellValue();
//                if (DateUtil.isValidExcelDate(numericValue)) {
//                    Date date = DateUtil.getJavaDate(numericValue);
//                    return sdf.format(date);
//                }
//                return String.valueOf((long) numericValue);
//            }
//        } catch (Exception e) {
//            return "";
//        }
//        return "";
//    }
//
//    private double getCellValueAsDouble(Cell cell) {
//        if (cell == null) return 0;
//        try {
//            switch (cell.getCellType()) {
//                case NUMERIC:
//                    return cell.getNumericCellValue();
//                case STRING:
//                    String cleanVal = cell.getStringCellValue().trim()
//                            .replace("INR", "").replace(",", "");
//                    return Double.parseDouble(cleanVal);
//                default:
//                    return 0;
//            }
//        } catch (Exception e) {
//            return 0;
//        }
//    }
//}



//
//package com.recobot.recobot.service;
//
//import com.recobot.recobot.dto.InvoiceRecord;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//import org.apache.pdfbox.pdmodel.PDDocument;
//import org.apache.pdfbox.text.PDFTextStripper;
//
//import java.io.InputStream;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.Iterator;
//import java.util.List;
//
//@Service
//public class FileParserService {
//
//    public List<InvoiceRecord> parseFile(MultipartFile file) {
//        List<InvoiceRecord> records = new ArrayList<>();
//        try {
//            String fileName = file.getOriginalFilename();
//            if (fileName == null) throw new RuntimeException("Invalid file");
//            fileName = fileName.toLowerCase();
//
//            if (fileName.endsWith(".csv")) {
//                records = parseCSV(file);
//            } else if (fileName.endsWith(".pdf")) {
//                records = parsePDF(file);
//            } else {
//                records = parseExcel(file);
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Error parsing file: " + e.getMessage());
//        }
//        return records;
//    }
//
//    private List<InvoiceRecord> parseExcel(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        Workbook workbook = new XSSFWorkbook(is);
//        Sheet sheet = workbook.getSheetAt(0);
//        Iterator<Row> rows = sheet.iterator();
//
//        boolean firstRow = true;
//        while (rows.hasNext()) {
//            Row row = rows.next();
//            if (firstRow) { firstRow = false; continue; }
//            if (row == null || row.getCell(0) == null) continue;
//
//            String date = getCellValueAsDate(row.getCell(0));       
//            String invoiceNo = getCellValueAsString(row.getCell(2)); 
//            double amount = getCellValueAsDouble(row.getCell(5));    
//
//            if (invoiceNo.equalsIgnoreCase("total") || date.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                continue;
//            }
//            list.add(new InvoiceRecord(invoiceNo, date, amount));
//        }
//        workbook.close();
//        return list;
//    }
//
//    private List<InvoiceRecord> parseCSV(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        InputStream is = file.getInputStream();
//        String content = new String(is.readAllBytes());
//        String[] lines = content.split("\n");
//
//        for (int i = 1; i < lines.length; i++) {
//            String line = lines[i].trim();
//            if (line.isEmpty()) continue;
//            
//            String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
//
//            if (data.length >= 6) {
//                try {
//                    String date = data[0].replace("\"", "").trim();
//                    String invoiceNo = data[2].replace("\"", "").trim();
//                    double amount = cleanAndParseDouble(data[5]);
//
//                    if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                        continue;
//                    }
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    private List<InvoiceRecord> parsePDF(MultipartFile file) throws Exception {
//        List<InvoiceRecord> list = new ArrayList<>();
//        PDDocument document = PDDocument.load(file.getInputStream());
//        PDFTextStripper stripper = new PDFTextStripper();
//        String text = stripper.getText(document);
//        document.close();
//        String[] lines = text.split("\n");
//
//        for (String line : lines) {
//            line = line.trim();
//            if (line.isEmpty()) continue;
//            String[] data = line.split("\\s+");
//
//            if (data.length >= 6) {
//                try {
//                    String date = data[0];
//                    String invoiceNo = data[2];
//                    
//                    // PDF often separates minus signs or currency, grab full ending tokens
//                    String rawAmount = data[data.length - 1];
//                    if (line.contains("-") && !rawAmount.contains("-")) {
//                        rawAmount = "-" + rawAmount; 
//                    }
//                    
//                    double amount = cleanAndParseDouble(rawAmount);
//
//                    if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
//                        continue;
//                    }
//                    list.add(new InvoiceRecord(invoiceNo, date, amount));
//                } catch (Exception ignored) {}
//            }
//        }
//        return list;
//    }
//
//    // 🛠️ UNIVERSAL ROBUST NUMBER SANITIZATION ENGINE
//    private double cleanAndParseDouble(String rawVal) {
//        if (rawVal == null) return 0.0;
//        try {
//            // Remove quotes, currency codes, spaces, and thousand-separator commas
//            String clean = rawVal.replace("\"", "")
//                                 .replace("INR", "")
//                                 .replace(",", "")
//                                 .trim();
//            
//            // Handle specific accounting formats like (164,650.00) being negative
//            if (clean.startsWith("(") && clean.endsWith(")")) {
//                clean = "-" + clean.substring(1, clean.length() - 1);
//            }
//            
//            return Double.parseDouble(clean);
//        } catch (NumberFormatException e) {
//            return 0.0;
//        }
//    }
//
//    private String getCellValueAsString(Cell cell) {
//        if (cell == null) return "";
//        switch (cell.getCellType()) {
//            case STRING: return cell.getStringCellValue().trim();
//            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
//            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
//            case FORMULA:
//                try { return cell.getStringCellValue().trim(); } 
//                catch (Exception e) { return String.valueOf((long) cell.getNumericCellValue()); }
//            default: return "";
//        }
//    }
//
//    private String getCellValueAsDate(Cell cell) {
//        if (cell == null) return "";
//        try {
//            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
//            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
//                return sdf.format(cell.getDateCellValue());
//            }
//            if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
//        } catch (Exception ignored) {}
//        return "";
//    }
//
//    private double getCellValueAsDouble(Cell cell) {
//        if (cell == null) return 0;
//        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
//        if (cell.getCellType() == CellType.STRING) return cleanAndParseDouble(cell.getStringCellValue());
//        return 0;
//    }
//}










package com.recobot.recobot.service;

import com.recobot.recobot.dto.InvoiceRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class FileParserService {

    public List<InvoiceRecord> parseFile(MultipartFile file) {
        List<InvoiceRecord> records = new ArrayList<>();
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null) throw new RuntimeException("Invalid file");
            fileName = fileName.toLowerCase();

            if (fileName.endsWith(".csv")) {
                records = parseCSV(file);
            } else if (fileName.endsWith(".pdf")) {
                records = parsePDF(file);
            } else {
                records = parseExcel(file);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error parsing file: " + e.getMessage());
        }
        return records;
    }

    private List<InvoiceRecord> parseExcel(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            int dateIdx = 0, invIdx = 2, amtIdx = 5; // Default fallback to 6-column settings

            if (rows.hasNext()) {
                Row headerRow = rows.next();
                if (headerRow != null) {
                    // Inspect columns dynamically
                    int lastCellNum = headerRow.getLastCellNum();
                    if (lastCellNum <= 4) { 
                        // Dynamic adjustment for 3-column schema (DATE, BILL NO, AMOUNT)
                        dateIdx = 0;
                        invIdx = 1;
                        amtIdx = 2;
                    }
                }
            }

            while (rows.hasNext()) {
                Row row = rows.next();
                if (row == null || row.getCell(dateIdx) == null) continue;

                String date = getCellValueAsDate(row.getCell(dateIdx));       
                String invoiceNo = getCellValueAsString(row.getCell(invIdx)); 
                double amount = getCellValueAsDouble(row.getCell(amtIdx));    

                if (invoiceNo.equalsIgnoreCase("total") || date.equalsIgnoreCase("total") || invoiceNo.isEmpty() || date.toLowerCase().contains("date")) {
                    continue;
                }
                list.add(new InvoiceRecord(invoiceNo, date, amount));
            }
        }
        return list;
    }

    private List<InvoiceRecord> parseCSV(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        try (InputStream is = file.getInputStream()) {
            String content = new String(is.readAllBytes());
            String[] lines = content.split("\n");

            if (lines.length <= 1) return list;

            int dateIdx = 0, invIdx = 2, amtIdx = 5; // Default configuration fallback
            String headerLine = lines[0].trim();
            String[] headers = headerLine.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            if (headers.length <= 4) {
                dateIdx = 0;
                invIdx = 1;
                amtIdx = 2;
            }

            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                
                String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (data.length > Math.max(invIdx, amtIdx)) {
                    try {
                        String date = data[dateIdx].replace("\"", "").trim();
                        String invoiceNo = data[invIdx].replace("\"", "").trim();
                        double amount = cleanAndParseDouble(data[amtIdx]);

                        if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty() || date.toLowerCase().contains("date")) {
                            continue;
                        }
                        list.add(new InvoiceRecord(invoiceNo, date, amount));
                    } catch (Exception ignored) {}
                }
            }
        }
        return list;
    }

    private List<InvoiceRecord> parsePDF(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            String[] lines = text.split("\n");

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.toLowerCase().contains("posting date") || line.toLowerCase().contains("bill no")) continue;
                String[] data = line.split("\\s+");

                // Layout evaluation for PDF contents
                if (data.length >= 3) {
                    try {
                        String date = data[0];
                        String invoiceNo = "";
                        double amount = 0.0;

                        if (line.contains("A/P Invoices") || line.contains("A/R Invoices") || data.length >= 6) {
                            // Standard 6-column Layout Configuration
                            invoiceNo = data[2];
                            String rawAmount = data[data.length - 1];
                            if (line.contains("-") && !rawAmount.contains("-")) {
                                rawAmount = "-" + rawAmount; 
                            }
                            amount = cleanAndParseDouble(rawAmount);
                        } else {
                            // Standard 3-column Layout Configuration
                            invoiceNo = data[1];
                            amount = cleanAndParseDouble(data[2]);
                        }

                        if (invoiceNo.equalsIgnoreCase("total") || invoiceNo.isEmpty()) {
                            continue;
                        }
                        list.add(new InvoiceRecord(invoiceNo, date, amount));
                    } catch (Exception ignored) {}
                }
            }
        }
        return list;
    }

    private double cleanAndParseDouble(String rawVal) {
        if (rawVal == null) return 0.0;
        try {
            String clean = rawVal.replace("\"", "")
                                 .replace("INR", "")
                                 .replace(",", "")
                                 .trim();
            
            if (clean.startsWith("(") && clean.endsWith(")")) {
                clean = "-" + clean.substring(1, clean.length() - 1);
            }
            
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return cell.getStringCellValue().trim(); } 
                catch (Exception e) { return String.valueOf((long) cell.getNumericCellValue()); }
            default: return "";
        }
    }

    private String getCellValueAsDate(Cell cell) {
        if (cell == null) return "";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return sdf.format(cell.getDateCellValue());
            }
            if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        } catch (Exception ignored) {}
        return "";
    }

    private double getCellValueAsDouble(Cell cell) {
        if (cell == null) return 0;
        if (cell.getCellType() == CellType.NUMERIC) return cell.getNumericCellValue();
        if (cell.getCellType() == CellType.STRING) return cleanAndParseDouble(cell.getStringCellValue());
        return 0;
    }
}