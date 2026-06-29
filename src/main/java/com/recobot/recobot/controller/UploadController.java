package com.recobot.recobot.controller;

import com.recobot.recobot.dto.InvoiceRecord;
import com.recobot.recobot.dto.ComparisonResult;
import com.recobot.recobot.service.FileParserService;
import com.recobot.recobot.service.ComparisonService;
import com.recobot.recobot.service.ReportStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin("*") 
public class UploadController {

    @Autowired
    private FileParserService fileParserService;

    @Autowired
    private ComparisonService comparisonService;

    // 🔥 FIX: Added storage service
    @Autowired
    private ReportStorageService reportStorageService;

    // =========================
    // STEP 1 + STEP 2: UPLOAD + COMPARE
    // =========================
    @PostMapping("/upload")
    public Map<String, Object> uploadFiles(
            @RequestParam("sellerFile") MultipartFile sellerFile,
            @RequestParam("receiverFile") MultipartFile receiverFile
    ) {

        // STEP 1: PARSE FILES
        List<InvoiceRecord> sellerData = fileParserService.parseFile(sellerFile);
        List<InvoiceRecord> receiverData = fileParserService.parseFile(receiverFile);

        // STEP 2: COMPARE DATA
        List<ComparisonResult> results =
                comparisonService.compare(sellerData, receiverData);

        // 🔥 STEP 3: STORE RESULTS FOR DOWNLOAD (IMPORTANT FIX)
        reportStorageService.saveResults(results);

        // STEP 4: RESPONSE
        Map<String, Object> response = new HashMap<>();

        response.put("message", "Files compared successfully");
        response.put("sellerRecords", sellerData.size());
        response.put("receiverRecords", receiverData.size());
        response.put("results", results);

        return response;
    }
}
