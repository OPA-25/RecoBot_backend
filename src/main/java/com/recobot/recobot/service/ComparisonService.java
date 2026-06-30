//package com.recobot.recobot.service;
//
//
//
//
//
//import com.recobot.recobot.dto.InvoiceRecord;
//import com.recobot.recobot.dto.ComparisonResult;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//
//@Service
//public class ComparisonService {
//
//    public List<ComparisonResult> compare(
//            List<InvoiceRecord> sellerList,
//            List<InvoiceRecord> receiverList
//    ) {
//
//        List<ComparisonResult> resultList = new ArrayList<>();
//
//        // Convert receiver list to map for fast lookup
//        Map<String, InvoiceRecord> receiverMap = new HashMap<>();
//
//        for (InvoiceRecord r : receiverList) {
//            receiverMap.put(r.getInvoiceNo(), r);
//        }
//
//        // Compare seller vs receiver
//        for (InvoiceRecord seller : sellerList) {
//
//            InvoiceRecord receiver = receiverMap.get(seller.getInvoiceNo());
//
//            if (receiver == null) {
//                resultList.add(new ComparisonResult(
//                        seller.getInvoiceNo(),
//                        seller.getAmount(),
//                        null,
//                        seller.getDate(),
//                        null,
//                        "MISSING IN PURCHASER"
//                ));
//                continue;
//            }
//
//            boolean amountMatch = seller.getAmount() == receiver.getAmount();
//            boolean dateMatch = seller.getDate().equals(receiver.getDate());
//
//            String status;
//
//            if (amountMatch && dateMatch) {
//                status = "MATCH";
//            } else if (!amountMatch && dateMatch) {
//                status = "AMOUNT MISMATCH";
//            } else if (amountMatch && !dateMatch) {
//                status = "DATE MISMATCH";
//            } else {
//                status = "FULL MISMATCH";
//            }
//
//            resultList.add(new ComparisonResult(
//                    seller.getInvoiceNo(),
//                    seller.getAmount(),
//                    receiver.getAmount(),
//                    seller.getDate(),
//                    receiver.getDate(),
//                    status
//            ));
//        }
//
//        return resultList;
//    }
//}
//



//
//
//package com.recobot.recobot.service;
//
//import com.recobot.recobot.dto.InvoiceRecord;
//import com.recobot.recobot.dto.ComparisonResult;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//
//@Service
//public class ComparisonService {
//
//    private static class DateDataGroup {
//        List<String> invoices = new ArrayList<>();
//        double runningSum = 0.0;
//    }
//
//    public List<ComparisonResult> compare(List<InvoiceRecord> sellerList, List<InvoiceRecord> receiverList) {
//        List<ComparisonResult> resultList = new ArrayList<>();
//
//        // 1. Group Seller values by Date
//        Map<String, DateDataGroup> sellerGroups = new HashMap<>();
//        for (InvoiceRecord row : sellerList) {
//            if (row.getDate() == null || row.getDate().trim().isEmpty()) continue;
//            sellerGroups.computeIfAbsent(row.getDate().trim(), k -> new DateDataGroup());
//            DateDataGroup group = sellerGroups.get(row.getDate().trim());
//            if (row.getInvoiceNo() != null && !row.getInvoiceNo().trim().isEmpty()) {
//                group.invoices.add(row.getInvoiceNo().trim());
//            }
//            group.runningSum += row.getAmount();
//        }
//
//        // 2. Group Purchaser (Receiver) values by Date
//        Map<String, DateDataGroup> receiverGroups = new HashMap<>();
//        for (InvoiceRecord row : receiverList) {
//            if (row.getDate() == null || row.getDate().trim().isEmpty()) continue;
//            receiverGroups.computeIfAbsent(row.getDate().trim(), k -> new DateDataGroup());
//            DateDataGroup group = receiverGroups.get(row.getDate().trim());
//            if (row.getInvoiceNo() != null && !row.getInvoiceNo().trim().isEmpty()) {
//                group.invoices.add(row.getInvoiceNo().trim());
//            }
//            group.runningSum += row.getAmount();
//        }
//
//        // 3. Compile list of all discrete historical dates
//        Set<String> uniqueDates = new HashSet<>();
//        uniqueDates.addAll(sellerGroups.keySet());
//        uniqueDates.addAll(receiverGroups.keySet());
//
//        // 4. Generate structured evaluations
//        for (String targetDate : uniqueDates) {
//            DateDataGroup sellerGroup = sellerGroups.get(targetDate);
//            DateDataGroup receiverGroup = receiverGroups.get(targetDate);
//
//            String sellerInvoices = (sellerGroup != null && !sellerGroup.invoices.isEmpty()) 
//                    ? String.join(", ", sellerGroup.invoices) : "-";
//            String receiverInvoices = (receiverGroup != null && !receiverGroup.invoices.isEmpty()) 
//                    ? String.join(", ", receiverGroup.invoices) : "-";
//
//            double sAmt = (sellerGroup != null) ? sellerGroup.runningSum : 0.0;
//            double rAmt = (receiverGroup != null) ? receiverGroup.runningSum : 0.0;
//
//            double totalSum = sAmt + rAmt;
//            double diff = Math.abs(sAmt - rAmt);
//            String statusNote;
//
//            if (sellerGroup == null) {
//                statusNote = "🔴 MISSING FROM SELLER";
//            } else if (receiverGroup == null) {
//                statusNote = "🔴 MISSING FROM PURCHASER";
//            } else if (diff == 0) {
//                statusNote = "🟢 MATCHED";
//            } else {
//                statusNote = "🔴 AMOUNT MISMATCH";
//            }
//
//            resultList.add(new ComparisonResult(
//                    sellerInvoices,
//                    receiverInvoices,
//                    targetDate,
//                    sAmt,
//                    rAmt,
//                    totalSum,
//                    diff,
//                    statusNote
//            ));
//        }
//
//        // Sort data chronologically prior to displaying
//        resultList.sort(Comparator.comparing(ComparisonResult::getDate));
//        return resultList;
//    }
//}














package com.recobot.recobot.service;

import com.recobot.recobot.dto.InvoiceRecord;
import com.recobot.recobot.dto.ComparisonResult;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class ComparisonService {

    private static class DateDataGroup {
        List<String> invoices = new ArrayList<>();
        double runningSum = 0.0;
    }

    public List<ComparisonResult> compare(List<InvoiceRecord> sellerList, List<InvoiceRecord> receiverList) {
        List<ComparisonResult> resultList = new ArrayList<>();

        // 1. Group Seller values by Date
        Map<String, DateDataGroup> sellerGroups = new HashMap<>();
        for (InvoiceRecord row : sellerList) {
            if (row.getDate() == null || row.getDate().trim().isEmpty()) continue;
            String targetDate = row.getDate().trim();
            sellerGroups.computeIfAbsent(targetDate, k -> new DateDataGroup());
            DateDataGroup group = sellerGroups.get(targetDate);
            if (row.getInvoiceNo() != null && !row.getInvoiceNo().trim().isEmpty()) {
                group.invoices.add(row.getInvoiceNo().trim());
            }
            group.runningSum += row.getAmount();
        }

        // 2. Group Purchaser (Receiver) values by Date
        Map<String, DateDataGroup> receiverGroups = new HashMap<>();
        for (InvoiceRecord row : receiverList) {
            if (row.getDate() == null || row.getDate().trim().isEmpty()) continue;
            String targetDate = row.getDate().trim();
            receiverGroups.computeIfAbsent(targetDate, k -> new DateDataGroup());
            DateDataGroup group = receiverGroups.get(targetDate);
            if (row.getInvoiceNo() != null && !row.getInvoiceNo().trim().isEmpty()) {
                group.invoices.add(row.getInvoiceNo().trim());
            }
            group.runningSum += row.getAmount();
        }

        // 3. Compile list of all discrete historical dates
        Set<String> uniqueDates = new HashSet<>();
        uniqueDates.addAll(sellerGroups.keySet());
        uniqueDates.addAll(receiverGroups.keySet());

        // 4. Generate structured evaluations
        for (String targetDate : uniqueDates) {
            DateDataGroup sellerGroup = sellerGroups.get(targetDate);
            DateDataGroup receiverGroup = receiverGroups.get(targetDate);

            String sellerInvoices = (sellerGroup != null && !sellerGroup.invoices.isEmpty()) 
                    ? String.join(", ", sellerGroup.invoices) : "-";
            String receiverInvoices = (receiverGroup != null && !receiverGroup.invoices.isEmpty()) 
                    ? String.join(", ", receiverGroup.invoices) : "-";

            double sAmt = (sellerGroup != null) ? sellerGroup.runningSum : 0.0;
            double rAmt = (receiverGroup != null) ? receiverGroup.runningSum : 0.0;

            double totalSum = sAmt + rAmt;
            double diff = Math.abs(sAmt - rAmt);
            String statusNote;

            // Handle condition checking with safe pricing margins
            if (sellerGroup == null || sAmt == 0) {
                statusNote = "🔴 MISSING FROM SELLER";
            } else if (receiverGroup == null || rAmt == 0) {
                statusNote = "🔴 MISSING FROM PURCHASER";
            } else if (diff < 0.01) { 
                statusNote = "🟢 MATCHED";
            } else {
                statusNote = "🔴 AMOUNT MISMATCH";
            }

            resultList.add(new ComparisonResult(
                    sellerInvoices,
                    receiverInvoices,
                    targetDate,
                    sAmt,
                    rAmt,
                    totalSum,
                    diff,
                    statusNote
            ));
        }

        // Sort data chronologically prior to displaying
        resultList.sort((r1, r2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                Date d1 = sdf.parse(r1.getDate());
                Date d2 = sdf.parse(r2.getDate());
                return d1.compareTo(d2);
            } catch (Exception e) {
                return r1.getDate().compareTo(r2.getDate()); // Fallback alphabetical sort
            }
        });

        return resultList;
    }
}