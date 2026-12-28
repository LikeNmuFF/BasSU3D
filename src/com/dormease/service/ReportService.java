package com.dormease.service;

import com.dormease.model.Bill;
import com.dormease.model.Room;
import com.dormease.model.Tenant;
import com.dormease.util.CsvUtil;
import com.dormease.util.DateUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Computes live dashboard KPIs and exports operational/financial CSV reports.
 */
public class ReportService {
    public static class DashboardSummary {
        public final int totalRooms;
        public final int totalBeds;
        public final int occupiedBeds;
        public final int availableBeds;
        public final double occupancyRate;
        public final int activeTenants;
        public final int expiringTenants;
        public final int openTickets;
        public final int highPriorityOpen;
        public final double monthlyCollections;
        public final double dailyCollections;
        public final double outstandingBalances;

        public DashboardSummary(int totalRooms, int totalBeds, int occupiedBeds, int availableBeds,
                                double occupancyRate, int activeTenants, int expiringTenants,
                                int openTickets, int highPriorityOpen, double monthlyCollections,
                                double dailyCollections, double outstandingBalances) {
            this.totalRooms = totalRooms;
            this.totalBeds = totalBeds;
            this.occupiedBeds = occupiedBeds;
            this.availableBeds = availableBeds;
            this.occupancyRate = occupancyRate;
            this.activeTenants = activeTenants;
            this.expiringTenants = expiringTenants;
            this.openTickets = openTickets;
            this.highPriorityOpen = highPriorityOpen;
            this.monthlyCollections = monthlyCollections;
            this.dailyCollections = dailyCollections;
            this.outstandingBalances = outstandingBalances;
        }
    }

    private final RoomService roomService;
    private final TenantService tenantService;
    private final BillingService billingService;
    private final MaintenanceService maintenanceService;
    private final AuthService authService;

    public ReportService(RoomService roomService, TenantService tenantService,
                         BillingService billingService, MaintenanceService maintenanceService,
                         AuthService authService) {
        this.roomService = roomService;
        this.tenantService = tenantService;
        this.billingService = billingService;
        this.maintenanceService = maintenanceService;
        this.authService = authService;
    }

    public DashboardSummary buildSummary() {
        List<Room> rooms = roomService.getAllRooms(false);
        int totalRooms = rooms.size();
        int totalBeds = 0;
        int occupiedBeds = 0;
        for (Room r : rooms) {
            if (!Room.STATUS_MAINTENANCE.equals(r.getStatus())) {
                totalBeds += r.getCapacity();
                occupiedBeds += Math.min(r.getCapacity(), roomService.getOccupiedCount(r.getId()));
            }
        }
        int availableBeds = Math.max(0, totalBeds - occupiedBeds);
        double occupancyRate = totalBeds == 0 ? 0.0 : (occupiedBeds * 100.0) / totalBeds;

        LocalDate today = LocalDate.now();
        String currentMonth = DateUtil.currentMonth();
        int activeTenants = tenantService.getActiveTenants().size();
        int expiringTenants = tenantService.countExpiringContracts(today);
        int openTickets = maintenanceService.countOpenTickets();
        int highOpen = maintenanceService.countHighPriorityOpen();

        double monthlyCollections = 0.0;
        double dailyCollections = 0.0;
        double outstandingBalances = 0.0;
        for (Bill b : billingService.getAllBills()) {
            if (currentMonth.equals(b.getBillingMonth())) {
                monthlyCollections += b.getAmountPaid();
            }
            if (today.equals(b.getLastPaymentDate())) {
                dailyCollections += b.getAmountPaid();
            }
            outstandingBalances += b.getRemainingBalance();
        }

        return new DashboardSummary(
            totalRooms, totalBeds, occupiedBeds, availableBeds, occupancyRate,
            activeTenants, expiringTenants, openTickets, highOpen,
            monthlyCollections, dailyCollections, outstandingBalances
        );
    }

    public void exportBillingCsv(Path targetFile) {
        authService.requireAdmin();
        String[] header = {
            "Bill ID", "Billing Month", "Tenant", "Room", "Due Date",
            "Base Rent", "Electricity", "Water", "Late Fee", "Waived",
            "Total Due", "Amount Paid", "Balance", "Status", "Receipt No"
        };
        List<String[]> rows = new ArrayList<>();
        for (Bill b : billingService.getAllBills()) {
            Tenant t = tenantService.getTenantById(b.getTenantId());
            Room r = roomService.getRoomById(b.getRoomId());
            rows.add(new String[]{
                b.getId(), b.getBillingMonth(),
                t == null ? b.getTenantId() : t.getFullName(),
                r == null ? b.getRoomId() : r.getRoomNumber(),
                DateUtil.format(b.getDueDate()),
                String.format("%.2f", b.getBaseRent()),
                String.format("%.2f", b.getElectricityFee()),
                String.format("%.2f", b.getWaterFee()),
                String.format("%.2f", b.getEffectiveLateFee()),
                String.valueOf(b.isLateFeeWaived()),
                String.format("%.2f", b.getTotalDue()),
                String.format("%.2f", b.getAmountPaid()),
                String.format("%.2f", b.getRemainingBalance()),
                b.getStatus(),
                b.getReceiptNumber() == null ? "" : b.getReceiptNumber()
            });
        }
        CsvUtil.writeAll(targetFile, header, rows);
    }
}
