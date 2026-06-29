package com.recobot.recobot.dto;



public class InvoiceRecord {

    private String invoiceNo;
    private String date;
    private double amount;

    public InvoiceRecord() {}

    public InvoiceRecord(String invoiceNo, String date, double amount) {
        this.invoiceNo = invoiceNo;
        this.date = date;
        this.amount = amount;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "InvoiceRecord{" +
                "invoiceNo='" + invoiceNo + '\'' +
                ", date='" + date + '\'' +
                ", amount=" + amount +
                '}';
    }
}