package com.dormease.model;

import java.time.LocalDate;

/**
 * Immutable snapshot used to preview, print, or save a payment receipt.
 */
public class PaymentReceipt {
    private final String receiptNumber;
    private final String billId;
    private final LocalDate paymentDate;
    private final String tenantName;
    private final String roomNumber;
    private final String billingMonth;
    private final double baseRent;
    private final double electricityFee;
    private final double waterFee;
    private final double lateFee;
    private final double totalDue;
    private final double amountPaid;
    private final double remainingBalance;
    private final String processedBy;

    public PaymentReceipt(String receiptNumber, String billId, LocalDate paymentDate,
                          String tenantName, String roomNumber, String billingMonth,
                          double baseRent, double electricityFee, double waterFee,
                          double lateFee, double totalDue, double amountPaid,
                          double remainingBalance, String processedBy) {
        this.receiptNumber = receiptNumber;
        this.billId = billId;
        this.paymentDate = paymentDate;
        this.tenantName = tenantName;
        this.roomNumber = roomNumber;
        this.billingMonth = billingMonth;
        this.baseRent = baseRent;
        this.electricityFee = electricityFee;
        this.waterFee = waterFee;
        this.lateFee = lateFee;
        this.totalDue = totalDue;
        this.amountPaid = amountPaid;
        this.remainingBalance = remainingBalance;
        this.processedBy = processedBy;
    }

    public String getReceiptNumber() { return receiptNumber; }
    public String getBillId() { return billId; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getTenantName() { return tenantName; }
    public String getRoomNumber() { return roomNumber; }
    public String getBillingMonth() { return billingMonth; }
    public double getBaseRent() { return baseRent; }
    public double getElectricityFee() { return electricityFee; }
    public double getWaterFee() { return waterFee; }
    public double getLateFee() { return lateFee; }
    public double getTotalDue() { return totalDue; }
    public double getAmountPaid() { return amountPaid; }
    public double getRemainingBalance() { return remainingBalance; }
    public String getProcessedBy() { return processedBy; }
}
