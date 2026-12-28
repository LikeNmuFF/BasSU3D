package com.dormease.controller;

import com.dormease.model.Bill;
import com.dormease.model.PaymentReceipt;
import com.dormease.model.SystemSettings;
import com.dormease.service.BillingService;
import com.dormease.util.DateUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Mediates billing generation, payment processing, late-fee waivers, and receipt previews.
 */
public class BillingController {
    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    public SystemSettings getSettings() {
        return billingService.getSettings();
    }

    public void updateSettings(String electricityText, String waterText, String graceDaysText, String dailyLateFeeText) {
        double elec = parseDouble(electricityText, "Electricity fee");
        double water = parseDouble(waterText, "Water fee");
        int grace = parseInt(graceDaysText, "Grace period days");
        double late = parseDouble(dailyLateFeeText, "Daily late fee");
        billingService.updateSettings(elec, water, grace, late);
    }

    public List<Bill> getBills(String monthFilter, String statusFilter) {
        return billingService.filterBills(monthFilter, statusFilter);
    }

    public List<String> getAvailableMonths() {
        return billingService.getAvailableMonths();
    }

    public LocalDate defaultDueDate(String month) {
        return billingService.defaultDueDate(month);
    }

    public long getOverdueDays(Bill bill) {
        LocalDate reference = Bill.STATUS_PAID.equals(bill.getStatus()) && bill.getLastPaymentDate() != null
            ? bill.getLastPaymentDate() : LocalDate.now();
        return billingService.calculateOverdueDays(bill.getDueDate(), reference);
    }

    public Bill generateBill(String tenantId, String billingMonth, String dueDateText,
                             String electricityText, String waterText) {
        LocalDate dueDate = DateUtil.parseRequired(dueDateText, "Due date");
        double elec = parseDouble(electricityText, "Electricity fee");
        double water = parseDouble(waterText, "Water fee");
        return billingService.generateBill(tenantId, billingMonth.trim(), dueDate, elec, water);
    }

    public int generateMonthlyBillsForAllActive(String billingMonth, String dueDateText,
                                               String electricityText, String waterText) {
        LocalDate dueDate = DateUtil.parseRequired(dueDateText, "Due date");
        double elec = parseDouble(electricityText, "Electricity fee");
        double water = parseDouble(waterText, "Water fee");
        return billingService.generateMonthlyBillsForAllActive(billingMonth.trim(), dueDate, elec, water);
    }

    public PaymentReceipt recordPayment(String billId, String amountText, String paymentDateText) {
        double amount = parseDouble(amountText, "Payment amount");
        LocalDate date = DateUtil.parseRequired(paymentDateText, "Payment date");
        return billingService.recordPayment(billId, amount, date);
    }

    public Bill waiveOrAdjustLateFee(String billId, String newLateFeeText, boolean waive) {
        double lateFee = waive ? 0.0 : parseDouble(newLateFeeText, "Late fee");
        return billingService.waiveOrAdjustLateFee(billId, lateFee, waive);
    }

    public PaymentReceipt buildReceipt(Bill bill) {
        return billingService.buildReceipt(bill);
    }

    private int parseInt(String raw, String field) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    private double parseDouble(String raw, String field) {
        try {
            return Double.parseDouble(raw.trim().replace(",", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }
}
