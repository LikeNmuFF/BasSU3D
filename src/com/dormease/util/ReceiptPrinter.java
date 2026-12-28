package com.dormease.util;

import com.dormease.model.PaymentReceipt;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Formats, prints (via java.awt.print), and exports payment receipts.
 */
public final class ReceiptPrinter implements Printable {
    private final String[] lines;

    public ReceiptPrinter(PaymentReceipt receipt) {
        this.lines = formatReceipt(receipt).split("\\R");
    }

    public static String money(double amount) {
        return String.format(Locale.US, "PHP %,.2f", amount);
    }

    public static String formatReceipt(PaymentReceipt r) {
        String divider = "============================================";
        String thin = "--------------------------------------------";
        StringBuilder sb = new StringBuilder();
        sb.append(divider).append('\n');
        sb.append("                  DORMEASE                  \n");
        sb.append("   Boarding House & Dormitory Management    \n");
        sb.append("          OFFICIAL PAYMENT RECEIPT          \n");
        sb.append(divider).append('\n');
        sb.append(String.format("Receipt No.   : %s%n", r.getReceiptNumber()));
        sb.append(String.format("Bill ID       : %s%n", r.getBillId()));
        sb.append(String.format("Payment Date  : %s%n", DateUtil.formatDisplay(r.getPaymentDate())));
        sb.append(String.format("Billing Month : %s%n", r.getBillingMonth()));
        sb.append(thin).append('\n');
        sb.append(String.format("Tenant Name   : %s%n", r.getTenantName()));
        sb.append(String.format("Room Number   : %s%n", r.getRoomNumber()));
        sb.append(thin).append('\n');
        sb.append(lineItem("Base Monthly Rent", r.getBaseRent()));
        sb.append(lineItem("Electricity Charge", r.getElectricityFee()));
        sb.append(lineItem("Water Charge", r.getWaterFee()));
        sb.append(lineItem("Late Payment Penalty", r.getLateFee()));
        sb.append(thin).append('\n');
        sb.append(lineItem("TOTAL DUE", r.getTotalDue()));
        sb.append(lineItem("AMOUNT PAID", r.getAmountPaid()));
        sb.append(lineItem("REMAINING BALANCE", r.getRemainingBalance()));
        sb.append(divider).append('\n');
        sb.append(String.format("Processed By  : %s%n", r.getProcessedBy()));
        sb.append("Status        : ")
          .append(r.getRemainingBalance() <= 0.009 ? "PAID IN FULL" : "PARTIAL PAYMENT")
          .append('\n');
        sb.append(divider).append('\n');
        sb.append("      Thank you for your prompt payment.    \n");
        sb.append("   Keep this receipt for your own records.  \n");
        return sb.toString();
    }

    private static String lineItem(String label, double amount) {
        return String.format("%-26s %17s%n", label, money(amount));
    }

    public static boolean printReceipt(PaymentReceipt receipt) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("DormEase Receipt " + receipt.getReceiptNumber());
        job.setPrintable(new ReceiptPrinter(receipt));
        if (job.printDialog()) {
            job.print();
            return true;
        }
        return false;
    }

    public static void saveToFile(PaymentReceipt receipt, Path target) throws IOException {
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        Files.write(target, formatReceipt(receipt).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) graphics;
        g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        int y = 24;
        int lineHeight = 14;
        for (String line : lines) {
            g2.drawString(line, 24, y);
            y += lineHeight;
        }
        return PAGE_EXISTS;
    }
}
