package com.dormease.repository;

import com.dormease.model.Bill;
import com.dormease.util.CsvUtil;
import com.dormease.util.DateUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Local UTF-8 CSV repository for monthly rent, utility, and late-fee bills.
 */
public class BillRepository {
    private static final String[] HEADER = {
        "id", "tenantId", "roomId", "billingMonth", "dueDate", "baseRent",
        "electricityFee", "waterFee", "lateFee", "lateFeeWaived",
        "amountPaid", "status", "lastPaymentDate", "receiptNumber"
    };
    private final Path file;

    public BillRepository(Path dataDir) {
        this.file = dataDir.resolve("bills.csv");
    }

    public List<Bill> findAll() {
        List<Bill> list = new ArrayList<>();
        for (String[] row : CsvUtil.readAll(file, true)) {
            if (row.length < 14) {
                continue;
            }
            list.add(new Bill(
                row[0], row[1], row[2], row[3], DateUtil.parse(row[4]),
                Double.parseDouble(row[5]), Double.parseDouble(row[6]),
                Double.parseDouble(row[7]), Double.parseDouble(row[8]),
                Boolean.parseBoolean(row[9]), Double.parseDouble(row[10]),
                row[11], DateUtil.parse(row[12]), row[13]
            ));
        }
        return list;
    }

    public Bill findById(String id) {
        for (Bill b : findAll()) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    public void saveAll(List<Bill> bills) {
        List<String[]> rows = new ArrayList<>();
        for (Bill b : bills) {
            rows.add(new String[]{
                b.getId(), b.getTenantId(), b.getRoomId(), b.getBillingMonth(),
                DateUtil.format(b.getDueDate()), String.valueOf(b.getBaseRent()),
                String.valueOf(b.getElectricityFee()), String.valueOf(b.getWaterFee()),
                String.valueOf(b.getLateFee()), String.valueOf(b.isLateFeeWaived()),
                String.valueOf(b.getAmountPaid()), b.getStatus(),
                DateUtil.format(b.getLastPaymentDate()),
                b.getReceiptNumber() == null ? "" : b.getReceiptNumber()
            });
        }
        CsvUtil.writeAll(file, HEADER, rows);
    }
}
