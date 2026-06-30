//package com.recobot.recobot.controller;
//
//import com.recobot.recobot.dto.ComparisonResult;
//import com.recobot.recobot.service.ExcelReportService;
//import com.recobot.recobot.service.PdfReportService;
//import com.recobot.recobot.service.ReportStorageService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import org.springframework.http.*;
//
//import java.util.List; 
//
//@RestController
//@RequestMapping("/api/v1")
//@CrossOrigin("*")
//public class ReportController {
//
//    @Autowired
//    private ExcelReportService excelService;
//
//    @Autowired
//    private PdfReportService pdfService;
//
//    @Autowired
//    private ReportStorageService storageService;
//
//    // =========================
//    // EXCEL DOWNLOAD
//    // =========================
//    @GetMapping("/download/excel")
//    public ResponseEntity<byte[]> downloadExcel() {
//
//        List<ComparisonResult> results = storageService.getResults();
//
//        if (results == null || results.isEmpty()) {
//            throw new RuntimeException("No data available for Excel download");
//        }
//
//        byte[] data = excelService.generateExcelReport(results);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=RecoBot_report.xlsx")
//                .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                .body(data);
//    }
//
//    // =========================
//    // PDF DOWNLOAD
//    // =========================
//    @GetMapping("/download/pdf")
//    public ResponseEntity<byte[]> downloadPdf() {
//
//        List<ComparisonResult> results = storageService.getResults();
//
//        if (results == null || results.isEmpty()) {
//            throw new RuntimeException("No data available for PDF download");
//        }
//
//        byte[] data = pdfService.generatePdf(results);
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=RecoBot_report.pdf")
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(data);
//    }
//}


package com.recobot.recobot.controller;

import com.recobot.recobot.dto.ComparisonResult;
import com.recobot.recobot.service.ExcelReportService;
import com.recobot.recobot.service.PdfReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

import java.util.List; 

@RestController
@RequestMapping("/api/v1")
@CrossOrigin("*")
public class ReportController {

    @Autowired
    private ExcelReportService excelService;

    @Autowired
    private PdfReportService pdfService;

    // =========================
    // EXCEL DOWNLOAD (UPDATED TO POST)
    // =========================
    @PostMapping("/download/excel")
    public ResponseEntity<byte[]> downloadExcel(@RequestBody List<ComparisonResult> results) {

        // Validates the incoming payload data directly from the frontend UI state
        if (results == null || results.isEmpty()) {
            throw new RuntimeException("No data available for Excel download");
        }

        byte[] data = excelService.generateExcelReport(results);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=RecoBot_report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    // =========================
    // PDF DOWNLOAD (UPDATED TO POST)
    // =========================
    @PostMapping("/download/pdf")
    public ResponseEntity<byte[]> downloadPdf(@RequestBody List<ComparisonResult> results) {

        // Validates the incoming payload data directly from the frontend UI state
        if (results == null || results.isEmpty()) {
            throw new RuntimeException("No data available for PDF download");
        }

        byte[] data = pdfService.generatePdf(results);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=RecoBot_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }
}