package com.dormease.model;

import java.time.LocalDate;

/**
 * Represents a monthly itemized rent, utility, and late-fee bill.
 */
public class Bill {
    public static final String STATUS_UNPAID = "Unpaid";
    public static final String STATUS_PARTIAL = "Partially Paid";
    public static final String STATUS_PAID = "Paid";

    private String id;
    private String tenantId;
    private String roomId;
    private String billingMonth;
    private LocalDate dueDate;
    private double baseRent;
    private double electricityFee;
    private double waterFee;
    private double lateFee;
    private boolean lateFeeWaived;
    private double amountPaid;
    private String status;
    private LocalDate lastPaymentDate;
    private String receiptNumber;

    public Bill(String id, String tenantId, String roomId, String billingMonth, LocalDate dueDate,
                double baseRent, double electricityFee, double waterFee, double lateFee,
                boolean lateFeeWaived, double amountPaid, String status,
                LocalDate lastPaymentDate, String receiptNumber) {
        this.id = id;
        this.tenantId = tenantId;
        this.roomId = roomId;
        this.billingMonth = billingMonth;
        this.dueDate = dueDate;
        this.baseRent = baseRent;
        this.electricityFee = electricityFee;
        this.waterFee = waterFee;
        this.lateFee = lateFee;
        this.lateFeeWaived = lateFeeWaived;
        this.amountPaid = amountPaid;
        this.status = status;
        this.lastPaymentDate = lastPaymentDate;
        this.receiptNumber = receiptNumber;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getBillingMonth() { return billingMonth; }
    public void setBillingMonth(String billingMonth) { this.billingMonth = billingMonth; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public double getBaseRent() { return baseRent; }
    public void setBaseRent(double baseRent) { this.baseRent = baseRent; }

    public double getElectricityFee() { return electricityFee; }
    public void setElectricityFee(double electricityFee) { this.electricityFee = electricityFee; }

    public double getWaterFee() { return waterFee; }
    public void setWaterFee(double waterFee) { this.waterFee = waterFee; }

    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }

    public boolean isLateFeeWaived() { return lateFeeWaived; }
    public void setLateFeeWaived(boolean lateFeeWaived) { this.lateFeeWaived = lateFeeWaived; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getLastPaymentDate() { return lastPaymentDate; }
    public void setLastPaymentDate(LocalDate lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }

    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }

    public double getEffectiveLateFee() {
        return lateFeeWaived ? 0.0 : lateFee;
    }

    public double getTotalDue() {
        return baseRent + electricityFee + waterFee + getEffectiveLateFee();
    }

    public double getRemainingBalance() {
        return Math.max(0.0, getTotalDue() - amountPaid);
    }
}
