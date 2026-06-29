package com.recobot.recobot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ComparisonResult {

    private String invoiceNo;
    private Double sellerAmount;
    private Double receiverAmount;
    private String sellerDate;
    private String receiverDate;
    private String status;

    public ComparisonResult() {
    }

    public ComparisonResult(String invoiceNo,
                            Double sellerAmount,
                            Double receiverAmount,
                            String sellerDate,
                            String receiverDate,
                            String status) {

        this.invoiceNo = invoiceNo;
        this.sellerAmount = sellerAmount;
        this.receiverAmount = receiverAmount;
        this.sellerDate = sellerDate;
        this.receiverDate = receiverDate;
        this.status = status;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public Double getSellerAmount() {
        return sellerAmount;
    }

    public void setSellerAmount(Double sellerAmount) {
        this.sellerAmount = sellerAmount;
    }

    // Returned to React as purchaserAmount
    @JsonProperty("purchaserAmount")
    public Double getReceiverAmount() {
        return receiverAmount;
    }

    @JsonProperty("purchaserAmount")
    public void setReceiverAmount(Double receiverAmount) {
        this.receiverAmount = receiverAmount;
    }

    public String getSellerDate() {
        return sellerDate;
    }

    public void setSellerDate(String sellerDate) {
        this.sellerDate = sellerDate;
    }

    // Returned to React as purchaserDate
    @JsonProperty("purchaserDate")
    public String getReceiverDate() {
        return receiverDate;
    }

    @JsonProperty("purchaserDate")
    public void setReceiverDate(String receiverDate) {
        this.receiverDate = receiverDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
