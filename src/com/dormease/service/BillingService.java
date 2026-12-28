package com.dormease.service;

import com.dormease.model.Bill;
import com.dormease.model.PaymentReceipt;
import com.dormease.model.Room;
import com.dormease.model.SystemSettings;
import com.dormease.model.Tenant;
import com.dormease.repository.BillRepository;
import com.dormease.repository.SettingsRepository;
import com.dormease.util.DateUtil;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Computes itemized monthly rent/utility bills, overdue late fees, payments, and receipts.
 */
public class BillingService {
    private final BillRepository billRepo;
    private final SettingsRepository settingsRepo;
    private final TenantService tenantService;
    private final RoomService roomService;
    private final AuthService authService;

    public BillingService(BillRepository billRepo, SettingsRepository settingsRepo,
                          TenantService tenantService, RoomService roomService, AuthService authService) {
        this.billRepo = billRepo;
        this.settingsRepo = settingsRepo;
        this.tenantService = tenantService;
        this.roomService = roomService;
        this.authService = authService;
    }

    public SystemSettings getSettings() {
        return settingsRepo.load();
    }

    public void updateSettings(double electricityFee, double waterFee, int gracePeriodDays, double dailyLateFee) {
        authService.requireAdmin();
        if (electricityFee < 0 || waterFee < 0 || dailyLateFee < 0) {
            throw new IllegalArgumentException("Fees cannot be negative.");
        }
        if (gracePeriodDays < 0) {
            throw new IllegalArgumentException("Grace period days cannot be negative.");
        }
        settingsRepo.save(new SystemSettings(electricityFee, waterFee, gracePeriodDays, dailyLateFee));
    }

    public List<Bill> getAllBills() {
        return billRepo.findAll();
    }

    public List<Bill> filterBills(String monthFilter, String statusFilter) {
        String month = monthFilter == null ? "All" : monthFilter.trim();
        String status = statusFilter == null ? "All" : statusFilter.trim();
        List<Bill> result = new ArrayList<>();
        for (Bill b : billRepo.findAll()) {
            boolean matchesMonth = "All".equalsIgnoreCase(month) || b.getBillingMonth().equalsIgnoreCase(month);
            boolean matchesStatus = "All".equalsIgnoreCase(status) || b.getStatus().equalsIgnoreCase(status);
            if (matchesMonth && matchesStatus) {
                result.add(b);
            }
        }
        return result;
    }

    public long calculateOverdueDays(LocalDate dueDate, LocalDate asOfDate) {
        if (dueDate == null || asOfDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate, asOfDate);
        return Math.max(0, days);
    }

    public double calculateLateFee(LocalDate dueDate, LocalDate asOfDate, SystemSettings settings) {
        long overdueDays = calculateOverdueDays(dueDate, asOfDate);
        long chargeableDays = Math.max(0, overdueDays - settings.getGracePeriodDays());
        return chargeableDays * settings.getDailyLateFee();
    }

    public Bill generateBill(String tenantId, String billingMonth, LocalDate dueDate,
                             double electricityFee, double waterFee) {
        authService.requireAuthenticated();
        if (electricityFee < 0 || waterFee < 0) {
            throw new IllegalArgumentException("Utility fees cannot be negative.");
        }
        if (billingMonth == null || !billingMonth.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("Billing month must use YYYY-MM format.");
        }
        Tenant tenant = tenantService.getTenantById(tenantId);
        if (tenant == null || !tenant.isActive()) {
            throw new IllegalArgumentException("Select an active tenant to generate a bill.");
        }
        Room room = roomService.getRoomById(tenant.getRoomId());
        if (room == null) {
            throw new IllegalStateException("Tenant's assigned room could not be found.");
        }
        List<Bill> bills = billRepo.findAll();
        for (Bill existing : bills) {
            if (existing.getTenantId().equals(tenantId) && existing.getBillingMonth().equals(billingMonth)) {
                throw new IllegalStateException("A bill already exists for " + tenant.getFullName() + " in " + billingMonth + ".");
            }
        }

        SystemSettings settings = settingsRepo.load();
        double lateFee = calculateLateFee(dueDate, LocalDate.now(), settings);
        String id = nextBillId(bills);
        Bill bill = new Bill(
            id, tenant.getId(), room.getId(), billingMonth, dueDate,
            room.getMonthlyRate(), electricityFee, waterFee, lateFee, false,
            0.0, Bill.STATUS_UNPAID, null, ""
        );
        bills.add(bill);
        billRepo.saveAll(bills);
        return bill;
    }

    public int generateMonthlyBillsForAllActive(String billingMonth, LocalDate dueDate,
                                               double electricityFee, double waterFee) {
        authService.requireAuthenticated();
        int created = 0;
        for (Tenant tenant : tenantService.getActiveTenants()) {
            try {
                generateBill(tenant.getId(), billingMonth, dueDate, electricityFee, waterFee);
                created++;
            } catch (IllegalStateException ignored) {
                // Skip tenants who already have a bill for this billing month
            }
        }
        return created;
    }

    public PaymentReceipt recordPayment(String billId, double paymentAmount, LocalDate paymentDate) {
        authService.requireAuthenticated();
        if (paymentAmount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date is required.");
        }
        List<Bill> bills = billRepo.findAll();
        Bill bill = findById(bills, billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        if (Bill.STATUS_PAID.equals(bill.getStatus())) {
            throw new IllegalStateException("This bill is already paid in full.");
        }

        // Recompute late fee as of payment date if not waived
        if (!bill.isLateFeeWaived()) {
            SystemSettings settings = settingsRepo.load();
            double updatedLateFee = calculateLateFee(bill.getDueDate(), paymentDate, settings);
            bill.setLateFee(Math.max(bill.getLateFee(), updatedLateFee));
        }

        double balanceBefore = bill.getRemainingBalance();
        if (paymentAmount > balanceBefore + 0.01) {
            throw new IllegalArgumentException(
                String.format("Payment exceeds remaining balance (PHP %,.2f).", balanceBefore));
        }

        double newPaid = bill.getAmountPaid() + paymentAmount;
        bill.setAmountPaid(newPaid);
        bill.setLastPaymentDate(paymentDate);
        if (bill.getReceiptNumber() == null || bill.getReceiptNumber().isEmpty()) {
            bill.setReceiptNumber(nextReceiptNumber(bills));
        }
        bill.setStatus(bill.getRemainingBalance() <= 0.009 ? Bill.STATUS_PAID : Bill.STATUS_PARTIAL);
        billRepo.saveAll(bills);
        return buildReceipt(bill);
    }

    public Bill waiveOrAdjustLateFee(String billId, double newLateFee, boolean waive) {
        authService.requireAdmin();
        if (newLateFee < 0) {
            throw new IllegalArgumentException("Late fee cannot be negative.");
        }
        List<Bill> bills = billRepo.findAll();
        Bill bill = findById(bills, billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        bill.setLateFeeWaived(waive);
        if (!waive) {
            bill.setLateFee(newLateFee);
        }
        if (bill.getAmountPaid() <= 0.009) {
            bill.setStatus(Bill.STATUS_UNPAID);
        } else if (bill.getRemainingBalance() <= 0.009) {
            bill.setStatus(Bill.STATUS_PAID);
        } else {
            bill.setStatus(Bill.STATUS_PARTIAL);
        }
        billRepo.saveAll(bills);
        return bill;
    }

    public PaymentReceipt buildReceipt(Bill bill) {
        Tenant tenant = tenantService.getTenantById(bill.getTenantId());
        Room room = roomService.getRoomById(bill.getRoomId());
        String tenantName = tenant == null ? bill.getTenantId() : tenant.getFullName();
        String roomNumber = room == null ? bill.getRoomId() : room.getRoomNumber();
        String receiptNo = (bill.getReceiptNumber() == null || bill.getReceiptNumber().isEmpty())
            ? "PREVIEW-" + bill.getId() : bill.getReceiptNumber();
        LocalDate payDate = bill.getLastPaymentDate() == null ? LocalDate.now() : bill.getLastPaymentDate();
        String processor = authService.getCurrentUser() == null
            ? "System" : authService.getCurrentUser().getFullName();

        return new PaymentReceipt(
            receiptNo, bill.getId(), payDate, tenantName, roomNumber,
            bill.getBillingMonth(), bill.getBaseRent(), bill.getElectricityFee(),
            bill.getWaterFee(), bill.getEffectiveLateFee(), bill.getTotalDue(),
            bill.getAmountPaid(), bill.getRemainingBalance(), processor
        );
    }

    public List<String> getAvailableMonths() {
        List<String> months = new ArrayList<>();
        months.add("All");
        String current = DateUtil.currentMonth();
        months.add(current);
        for (Bill b : billRepo.findAll()) {
            if (!months.contains(b.getBillingMonth())) {
                months.add(b.getBillingMonth());
            }
        }
        return months;
    }

    public LocalDate defaultDueDate(String billingMonth) {
        YearMonth ym = YearMonth.parse(billingMonth);
        return ym.atDay(5);
    }

    private Bill findById(List<Bill> bills, String id) {
        for (Bill b : bills) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    private String nextBillId(List<Bill> bills) {
        int max = 2000;
        for (Bill b : bills) {
            if (b.getId().startsWith("B-")) {
                try {
                    max = Math.max(max, Integer.parseInt(b.getId().substring(2)));
                } catch (NumberFormatException ignored) {}
            }
        }
        return "B-" + (max + 1);
    }

    private String nextReceiptNumber(List<Bill> bills) {
        int year = LocalDate.now().getYear();
        String prefix = "OR-" + year + "-";
        int max = 0;
        for (Bill b : bills) {
            String rn = b.getReceiptNumber();
            if (rn != null && rn.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(rn.substring(prefix.length())));
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
