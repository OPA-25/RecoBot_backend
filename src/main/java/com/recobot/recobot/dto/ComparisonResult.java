//package com.recobot.recobot.dto;
//
//import com.fasterxml.jackson.annotation.JsonProperty;
//
//public class ComparisonResult {
//
//    private String invoiceNo;
//    private Double sellerAmount;
//    private Double receiverAmount;
//    private String sellerDate;
//    private String receiverDate;
//    private String status;
//
//    public ComparisonResult() {
//    }
//
//    public ComparisonResult(String invoiceNo,
//                            Double sellerAmount,
//                            Double receiverAmount,
//                            String sellerDate,
//                            String receiverDate,
//                            String status) {
//
//        this.invoiceNo = invoiceNo;
//        this.sellerAmount = sellerAmount;
//        this.receiverAmount = receiverAmount;
//        this.sellerDate = sellerDate;
//        this.receiverDate = receiverDate;
//        this.status = status;
//    }
//
//    public String getInvoiceNo() {
//        return invoiceNo;
//    }
//
//    public void setInvoiceNo(String invoiceNo) {
//        this.invoiceNo = invoiceNo;
//    }
//
//    public Double getSellerAmount() {
//        return sellerAmount;
//    }
//
//    public void setSellerAmount(Double sellerAmount) {
//        this.sellerAmount = sellerAmount;
//    }
//
//    // Returned to React as purchaserAmount
//    @JsonProperty("purchaserAmount")
//    public Double getReceiverAmount() {
//        return receiverAmount;
//    }
//
//    @JsonProperty("purchaserAmount")
//    public void setReceiverAmount(Double receiverAmount) {
//        this.receiverAmount = receiverAmount;
//    }
//
//    public String getSellerDate() {
//        return sellerDate;
//    }
//
//    public void setSellerDate(String sellerDate) {
//        this.sellerDate = sellerDate;
//    }
//
//    // Returned to React as purchaserDate
//    @JsonProperty("purchaserDate")
//    public String getReceiverDate() {
//        return receiverDate;
//    }
//
//    @JsonProperty("purchaserDate")
//    public void setReceiverDate(String receiverDate) {
//        this.receiverDate = receiverDate;
//    }
//
//    public String getStatus() {
//        return status;
//    }
//
//    public void setStatus(String status) {
//        this.status = status;
//    }
//}



package com.recobot.recobot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ComparisonResult {

    private String sellerInvoice;
    private String purchaserInvoice;
    private String date;
    private double sellerAmount;
    private double receiverAmount; // Kept structurally for mapping properties
    private double grandTotal;
    private double difference;
    private String status;

    public ComparisonResult() {
    }

    public ComparisonResult(String sellerInvoice, String purchaserInvoice, String date, 
                            double sellerAmount, double receiverAmount, 
                            double grandTotal, double difference, String status) {
        this.sellerInvoice = sellerInvoice;
        this.purchaserInvoice = purchaserInvoice;
        this.date = date;
        this.sellerAmount = sellerAmount;
        this.receiverAmount = receiverAmount;
        this.grandTotal = grandTotal;
        this.difference = difference;
        this.status = status;
    }

    public String getSellerInvoice() {
        return sellerInvoice;
    }

    public void setSellerInvoice(String sellerInvoice) {
        this.sellerInvoice = sellerInvoice;
    }

    public String getPurchaserInvoice() {
        return purchaserInvoice;
    }

    public void setPurchaserInvoice(String purchaserInvoice) {
        this.purchaserInvoice = purchaserInvoice;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getSellerAmount() {
        return sellerAmount;
    }

    public void setSellerAmount(double sellerAmount) {
        this.sellerAmount = sellerAmount;
    }

    @JsonProperty("purchaserAmount")
    public double getReceiverAmount() {
        return receiverAmount;
    }

    @JsonProperty("purchaserAmount")
    public void setReceiverAmount(double receiverAmount) {
        this.receiverAmount = receiverAmount;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(double grandTotal) {
        this.grandTotal = grandTotal;
    }

    public double getDifference() {
        return difference;
    }

    public void setDifference(double difference) {
        this.difference = difference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}