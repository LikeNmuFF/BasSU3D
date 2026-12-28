package com.dormease.repository;

import com.dormease.model.Bill;
import com.dormease.model.MaintenanceTicket;
import com.dormease.model.Room;
import com.dormease.model.SystemSettings;
import com.dormease.model.Tenant;
import com.dormease.model.User;
import com.dormease.util.DateUtil;
import com.dormease.util.PasswordUtil;

import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Populates realistic sample boarding-house records on first launch.
 */
public final class DataSeeder {
    private DataSeeder() {}

    public static void seedIfEmpty(UserRepository userRepo, RoomRepository roomRepo,
                                   TenantRepository tenantRepo, BillRepository billRepo,
                                   TicketRepository ticketRepo, SettingsRepository settingsRepo) {
        if (Files.exists(userRepo.getFile())) {
            return;
        }

        LocalDate today = LocalDate.now();
        String month = DateUtil.currentMonth();

        List<User> users = Arrays.asList(
            new User("U-001", "admin", PasswordUtil.hashPassword("admin123"),
                "Elena Santos", User.ROLE_ADMIN, true),
            new User("U-002", "caretaker", PasswordUtil.hashPassword("care123"),
                "Ramon Villanueva", User.ROLE_CARETAKER, true)
        );
        userRepo.saveAll(users);

        settingsRepo.save(SystemSettings.defaults());

        List<Room> rooms = Arrays.asList(
            new Room("RM-101", "101", 1, Room.TYPE_SINGLE, 1, 6500.0, Room.STATUS_FULL, true),
            new Room("RM-102", "102", 1, Room.TYPE_DOUBLE, 2, 4500.0, Room.STATUS_PARTIAL, true),
            new Room("RM-103", "103", 1, Room.TYPE_BED_SPACER, 4, 3500.0, Room.STATUS_PARTIAL, true),
            new Room("RM-201", "201", 2, Room.TYPE_SINGLE, 1, 6800.0, Room.STATUS_AVAILABLE, true),
            new Room("RM-202", "202", 2, Room.TYPE_DOUBLE, 2, 4800.0, Room.STATUS_FULL, true),
            new Room("RM-203", "203", 2, Room.TYPE_BED_SPACER, 4, 3500.0, Room.STATUS_MAINTENANCE, true)
        );
        roomRepo.saveAll(rooms);

        List<Tenant> tenants = Arrays.asList(
            new Tenant("T-1001", "Mark Joseph Reyes", "0917-482-1190", "Liza Reyes (0917-200-3411)",
                "RM-101", "Bed A", today.minusMonths(5), today.plusMonths(7), 6500.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1002", "Alyssa Mae Cruz", "0918-551-2043", "Joel Cruz (0918-994-1122)",
                "RM-102", "Bed A", today.minusMonths(6), today.plusDays(12), 4500.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1003", "Carlo Mendoza", "0927-810-4432", "Teresa Mendoza (0927-331-7845)",
                "RM-103", "Bed A", today.minusMonths(4), today.plusMonths(2), 3500.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1004", "Jasmine Lim", "0995-312-8871", "Henry Lim (0995-110-2239)",
                "RM-103", "Bed B", today.minusMonths(5).minusDays(10), today.plusDays(18), 3500.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1005", "Daniel Torres", "0916-773-6102", "Grace Torres (0916-409-3310)",
                "RM-202", "Bed A", today.minusMonths(3), today.plusMonths(9), 4800.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1006", "Bea Patricia Tan", "0920-645-9918", "Victor Tan (0920-218-4510)",
                "RM-202", "Bed B", today.minusMonths(2), today.plusMonths(4), 4800.0, Tenant.STATUS_ACTIVE),
            new Tenant("T-1007", "Kevin Bautista", "0919-203-7741", "Rosa Bautista (0919-801-1267)",
                "RM-201", "Bed A", today.minusMonths(8), today.minusDays(15), 6800.0, Tenant.STATUS_MOVED_OUT)
        );
        tenantRepo.saveAll(tenants);

        List<Bill> bills = Arrays.asList(
            new Bill("B-2001", "T-1001", "RM-101", month, today.minusDays(2),
                6500.0, 520.0, 200.0, 0.0, false, 7220.0, Bill.STATUS_PAID, today.minusDays(3), "OR-2026-001"),
            new Bill("B-2002", "T-1002", "RM-102", month, today.minusDays(12),
                4500.0, 480.0, 200.0, 350.0, false, 0.0, Bill.STATUS_UNPAID, null, ""),
            new Bill("B-2003", "T-1003", "RM-103", month, today.minusDays(1),
                3500.0, 350.0, 180.0, 0.0, false, 2000.0, Bill.STATUS_PARTIAL, today, "OR-2026-002"),
            new Bill("B-2004", "T-1004", "RM-103", month, today.plusDays(4),
                3500.0, 350.0, 180.0, 0.0, false, 0.0, Bill.STATUS_UNPAID, null, ""),
            new Bill("B-2005", "T-1005", "RM-202", month, today.minusDays(5),
                4800.0, 500.0, 200.0, 0.0, false, 5500.0, Bill.STATUS_PAID, today, "OR-2026-003"),
            new Bill("B-2006", "T-1006", "RM-202", month, today.minusDays(9),
                4800.0, 500.0, 200.0, 200.0, false, 3000.0, Bill.STATUS_PARTIAL, today.minusDays(1), "OR-2026-004"),
            new Bill("B-2007", "T-1001", "RM-101", today.minusMonths(1).toString().substring(0, 7),
                today.minusMonths(1), 6500.0, 490.0, 200.0, 0.0, false, 7190.0, Bill.STATUS_PAID,
                today.minusMonths(1).minusDays(2), "OR-2026-000")
        );
        billRepo.saveAll(bills);

        List<MaintenanceTicket> tickets = Arrays.asList(
            new MaintenanceTicket("MT-3001", "RM-102", "T-1002", today.minusDays(2),
                "Plumbing", MaintenanceTicket.PRIORITY_HIGH,
                "Bathroom faucet leaking continuously; shutoff valve needs washer replacement.",
                450.0, MaintenanceTicket.STATUS_OPEN),
            new MaintenanceTicket("MT-3002", "RM-203", "", today.minusDays(6),
                "Electrical", MaintenanceTicket.PRIORITY_HIGH,
                "Ceiling light flickering and wall outlet loose during room refurbishment.",
                1200.0, MaintenanceTicket.STATUS_IN_PROGRESS),
            new MaintenanceTicket("MT-3003", "RM-103", "T-1003", today.minusDays(4),
                "Furniture", MaintenanceTicket.PRIORITY_MEDIUM,
                "Study desk hinge loose on Bed A cabinet.",
                250.0, MaintenanceTicket.STATUS_OPEN),
            new MaintenanceTicket("MT-3004", "RM-101", "T-1001", today.minusDays(11),
                "Security", MaintenanceTicket.PRIORITY_LOW,
                "Replaced sliding window latch lubricant and adjusted alignment.",
                150.0, MaintenanceTicket.STATUS_RESOLVED)
        );
        ticketRepo.saveAll(tickets);
    }
}
