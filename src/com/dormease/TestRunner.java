package com.dormease;

import com.dormease.controller.*;
import com.dormease.model.*;
import com.dormease.repository.*;
import com.dormease.service.*;
import com.dormease.util.DateUtil;
import com.dormease.util.ReceiptPrinter;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Assert-based end-to-end verification across all 6 DormEase modules.
 * Run with: java -ea -cp bin com.dormease.TestRunner
 */
public class TestRunner {
    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("dormease-test-");
        try {
            UserRepository userRepo = new UserRepository(tmp);
            RoomRepository roomRepo = new RoomRepository(tmp);
            TenantRepository tenantRepo = new TenantRepository(tmp);
            BillRepository billRepo = new BillRepository(tmp);
            TicketRepository ticketRepo = new TicketRepository(tmp);
            SettingsRepository settingsRepo = new SettingsRepository(tmp);

            DataSeeder.seedIfEmpty(userRepo, roomRepo, tenantRepo, billRepo, ticketRepo, settingsRepo);

            AuthService authService = new AuthService(userRepo);
            RoomService roomService = new RoomService(roomRepo, tenantRepo, authService);
            TenantService tenantService = new TenantService(tenantRepo, roomService, authService);
            BillingService billingService = new BillingService(billRepo, settingsRepo, tenantService, roomService, authService);
            MaintenanceService maintenanceService = new MaintenanceService(ticketRepo, roomService, authService);
            ReportService reportService = new ReportService(roomService, tenantService, billingService, maintenanceService, authService);

            // 1. Auth & no plaintext passwords
            String usersCsv = new String(Files.readAllBytes(userRepo.getFile()), StandardCharsets.UTF_8);
            assert !usersCsv.contains("admin123") : "Plaintext admin password leaked";
            assert !usersCsv.contains("care123") : "Plaintext caretaker password leaked";
            expectThrows(SecurityException.class, () -> authService.login("admin", "wrong"));
            User admin = authService.login("admin", "admin123");
            assert admin.isAdmin();

            // 2. Rooms & auto-occupancy + over-capacity check
            Room newRoom = roomService.addRoom("301", 3, Room.TYPE_DOUBLE, 2, 5000.0);
            assert Room.STATUS_AVAILABLE.equals(newRoom.getStatus());
            Tenant t1 = tenantService.registerTenant("Ana Dela Cruz", "0917-000-0001", "Ben Dela Cruz",
                newRoom.getId(), "Bed A", LocalDate.now(), LocalDate.now().plusDays(15), 5000.0);
            assert Room.STATUS_PARTIAL.equals(roomService.getRoomById(newRoom.getId()).getStatus());
            Tenant t2 = tenantService.registerTenant("Luis Garcia", "0917-000-0002", "Mia Garcia",
                newRoom.getId(), "Bed B", LocalDate.now(), LocalDate.now().plusMonths(6), 5000.0);
            assert Room.STATUS_FULL.equals(roomService.getRoomById(newRoom.getId()).getStatus());
            expectThrows(IllegalStateException.class, () -> tenantService.registerTenant(
                "Extra Tenant", "0917-000-0003", "Guard", newRoom.getId(), "Bed C",
                LocalDate.now(), LocalDate.now().plusMonths(6), 5000.0));

            // 3. Expiring contract detection & move-out frees slot
            assert !tenantService.searchTenants("Ana Dela Cruz", "Expiring Soon").isEmpty();
            tenantService.moveOutTenant(t1.getId());
            assert Room.STATUS_PARTIAL.equals(roomService.getRoomById(newRoom.getId()).getStatus());
            tenantService.moveOutTenant(t2.getId());
            assert Room.STATUS_AVAILABLE.equals(roomService.getRoomById(newRoom.getId()).getStatus());

            // 4. Billing overdue days (ChronoUnit), late fee, partial/full payment, waiver, receipt
            Tenant active = tenantService.getActiveTenants().get(0);
            LocalDate pastDue = LocalDate.now().minusDays(10); // 10 days overdue, 5 grace = 5 * 50 = 250
            Bill bill = billingService.generateBill(active.getId(), "2026-01", pastDue, 400.0, 150.0);
            assert billingService.calculateOverdueDays(pastDue, LocalDate.now()) == 10;
            assert Math.abs(bill.getEffectiveLateFee() - 250.0) < 0.01 : "Expected 250 late fee, got " + bill.getEffectiveLateFee();
            PaymentReceipt r1 = billingService.recordPayment(bill.getId(), 1000.0, LocalDate.now());
            assert Bill.STATUS_PARTIAL.equals(billRepo.findById(bill.getId()).getStatus());
            assert ReceiptPrinter.formatReceipt(r1).contains("PARTIAL PAYMENT");
            double rem = billRepo.findById(bill.getId()).getRemainingBalance();
            PaymentReceipt r2 = billingService.recordPayment(bill.getId(), rem, LocalDate.now());
            assert Bill.STATUS_PAID.equals(billRepo.findById(bill.getId()).getStatus());
            assert ReceiptPrinter.formatReceipt(r2).contains("PAID IN FULL");
            // Admin late fee waiver
            Bill overdueBill = billingService.generateBill(active.getId(), "2026-02", pastDue, 400.0, 150.0);
            assert overdueBill.getEffectiveLateFee() > 0;
            Bill waived = billingService.waiveOrAdjustLateFee(overdueBill.getId(), 0.0, true);
            assert waived.isLateFeeWaived() && waived.getEffectiveLateFee() == 0.0;

            // 5. Maintenance filtering & persistence across fresh repository reload
            MaintenanceTicket ticket = maintenanceService.logTicket(
                newRoom.getId(), "", "Plumbing", MaintenanceTicket.PRIORITY_HIGH, "Sink leak check", 300.0);
            assert maintenanceService.filterTickets(MaintenanceTicket.STATUS_OPEN, MaintenanceTicket.PRIORITY_HIGH)
                .stream().anyMatch(x -> x.getId().equals(ticket.getId()));
            maintenanceService.updateTicket(ticket.getId(), MaintenanceTicket.STATUS_RESOLVED, "Fixed washer", 350.0);
            TicketRepository reloadedRepo = new TicketRepository(tmp);
            assert reloadedRepo.findAll().stream()
                .anyMatch(x -> x.getId().equals(ticket.getId()) && MaintenanceTicket.STATUS_RESOLVED.equals(x.getStatus()));

            // 6. Dashboard KPIs & CSV export
            ReportService.DashboardSummary sum = reportService.buildSummary();
            assert sum.totalRooms == 7;
            Path exportFile = tmp.resolve("export_bills.csv");
            reportService.exportBillingCsv(exportFile);
            assert Files.exists(exportFile) && Files.size(exportFile) > 50;

            // 7. Caretaker RBAC restrictions
            authService.logout();
            User caretaker = authService.login("caretaker", "care123");
            assert !caretaker.isAdmin();
            expectThrows(SecurityException.class, () -> roomService.addRoom("401", 4, Room.TYPE_SINGLE, 1, 5000.0));
            expectThrows(SecurityException.class, () -> billingService.updateSettings(100, 100, 3, 25));
            expectThrows(SecurityException.class, () -> billingService.waiveOrAdjustLateFee(overdueBill.getId(), 0, true));
            expectThrows(SecurityException.class, () -> tenantService.moveOutTenant(active.getId()));
            expectThrows(SecurityException.class, () -> reportService.exportBillingCsv(exportFile));
            // Caretaker CAN log maintenance and record payments
            MaintenanceTicket careTicket = maintenanceService.logTicket(
                newRoom.getId(), "", "Electrical", MaintenanceTicket.PRIORITY_LOW, "Bulb dim", 999.0);
            assert careTicket.getRepairCost() == 0.0 : "Caretaker must not set repair cost";

            // Validation checks
            expectThrows(IllegalArgumentException.class, () -> DateUtil.parseRequired("bad-date", "Date"));
            expectThrows(IllegalArgumentException.class, () -> billingService.recordPayment(overdueBill.getId(), -50, LocalDate.now()));

            System.out.println("PASS: All 6 DormEase modules, RBAC, persistence, billing math, and receipts verified.");
        } finally {
            Files.walk(tmp).sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
    }

    private static void expectThrows(Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName() + " but got " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " but no exception was thrown.");
    }
}
