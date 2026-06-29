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
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Service
public class FileParserService {

    public List<InvoiceRecord> parseFile(MultipartFile file) {
        List<InvoiceRecord> records = new ArrayList<>();
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                throw new RuntimeException("Invalid file");
            }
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

    // =========================
    // EXCEL PARSER (.xlsx) - FIXED MAPPING
    // =========================
    private List<InvoiceRecord> parseExcel(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        InputStream is = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rows = sheet.iterator();

        boolean firstRow = true;
        while (rows.hasNext()) {
            Row row = rows.next();
            if (firstRow) {
                firstRow = false;
                continue;
            }

            if (row == null || row.getCell(0) == null) continue;

            // ✅ FIXED: Column 0 is DATE, Column 1 is INVOICE/BILL NO
            String date = getCellValueAsDate(row.getCell(0));
            String invoiceNo = getCellValueAsString(row.getCell(1));
            double amount = getCellValueAsDouble(row.getCell(2));

            if (invoiceNo.equalsIgnoreCase("total") || date.equalsIgnoreCase("total")) {
                continue;
            }

            list.add(new InvoiceRecord(invoiceNo, date, amount));
        }
        workbook.close();
        return list;
    }

    // =========================
    // CSV PARSER - FIXED MAPPING
    // =========================
    private List<InvoiceRecord> parseCSV(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        InputStream is = file.getInputStream();
        String content = new String(is.readAllBytes());
        String[] lines = content.split("\n");

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            String[] data = line.split(",");

            if (data.length >= 3) {
                try {
                    // ✅ FIXED: Index 0 is DATE, Index 1 is INVOICE/BILL NO
                    String date = data[0].trim();
                    String invoiceNo = data[1].trim();
                    double amount = Double.parseDouble(data[2].trim());

                    if (invoiceNo.equalsIgnoreCase("total")) {
                        continue;
                    }

                    list.add(new InvoiceRecord(invoiceNo, date, amount));
                } catch (Exception ignored) {}
            }
        }
        return list;
    }

    // =========================
    // PDF PARSER - FIXED MAPPING
    // =========================
    private List<InvoiceRecord> parsePDF(MultipartFile file) throws Exception {
        List<InvoiceRecord> list = new ArrayList<>();
        PDDocument document = PDDocument.load(file.getInputStream());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        String[] lines = text.split("\n");

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] data = line.split("\\s+");

            if (data.length >= 3) {
                try {
                    // ✅ FIXED: Index 0 is DATE, Index 1 is INVOICE/BILL NO
                    String date = data[0];
                    String invoiceNo = data[1];
                    double amount = Double.parseDouble(data[2]);

                    if (invoiceNo.equalsIgnoreCase("total")) {
                        continue;
                    }

                    list.add(new InvoiceRecord(invoiceNo, date, amount));
                } catch (Exception ignored) {}
            }
        }
        return list;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private String getCellValueAsDate(Cell cell) {
        if (cell == null) return "";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                Date date = cell.getDateCellValue();
                return sdf.format(date);
            }
            if (cell.getCellType() == CellType.STRING) {
                return cell.getStringCellValue().trim();
            }
            if (cell.getCellType() == CellType.NUMERIC) {
                double numericValue = cell.getNumericCellValue();
                if (DateUtil.isValidExcelDate(numericValue)) {
                    Date date = DateUtil.getJavaDate(numericValue);
                    return sdf.format(date);
                }
                return String.valueOf((long) numericValue);
            }
        } catch (Exception e) {
            return "";
        }
        return "";
    }

    private double getCellValueAsDouble(Cell cell) {
        if (cell == null) return 0;
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    return Double.parseDouble(cell.getStringCellValue().trim());
                default:
                    return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }
}
