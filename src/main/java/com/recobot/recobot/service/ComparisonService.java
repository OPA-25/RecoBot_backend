package com.recobot.recobot.service;





import com.recobot.recobot.dto.InvoiceRecord;
import com.recobot.recobot.dto.ComparisonResult;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ComparisonService {

    public List<ComparisonResult> compare(
            List<InvoiceRecord> sellerList,
            List<InvoiceRecord> receiverList
    ) {

        List<ComparisonResult> resultList = new ArrayList<>();

        // Convert receiver list to map for fast lookup
        Map<String, InvoiceRecord> receiverMap = new HashMap<>();

        for (InvoiceRecord r : receiverList) {
            receiverMap.put(r.getInvoiceNo(), r);
        }

        // Compare seller vs receiver
        for (InvoiceRecord seller : sellerList) {

            InvoiceRecord receiver = receiverMap.get(seller.getInvoiceNo());

            if (receiver == null) {
                resultList.add(new ComparisonResult(
                        seller.getInvoiceNo(),
                        seller.getAmount(),
                        null,
                        seller.getDate(),
                        null,
                        "MISSING IN PURCHASER"
                ));
                continue;
            }

            boolean amountMatch = seller.getAmount() == receiver.getAmount();
            boolean dateMatch = seller.getDate().equals(receiver.getDate());

            String status;

            if (amountMatch && dateMatch) {
                status = "MATCH";
            } else if (!amountMatch && dateMatch) {
                status = "AMOUNT MISMATCH";
            } else if (amountMatch && !dateMatch) {
                status = "DATE MISMATCH";
            } else {
                status = "FULL MISMATCH";
            }

            resultList.add(new ComparisonResult(
                    seller.getInvoiceNo(),
                    seller.getAmount(),
                    receiver.getAmount(),
                    seller.getDate(),
                    receiver.getDate(),
                    status
            ));
        }

        return resultList;
    }
}

