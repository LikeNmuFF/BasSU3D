package com.dormease;

import com.dormease.controller.*;
import com.dormease.repository.*;
import com.dormease.service.*;
import com.dormease.view.LoginFrame;
import com.dormease.view.Theme;

import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * DormEase desktop entry point (Pure Java SE).
 */
public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        Theme.applyUiDefaults();

        Path dataDir = Paths.get("data");
        UserRepository userRepo = new UserRepository(dataDir);
        RoomRepository roomRepo = new RoomRepository(dataDir);
        TenantRepository tenantRepo = new TenantRepository(dataDir);
        BillRepository billRepo = new BillRepository(dataDir);
        TicketRepository ticketRepo = new TicketRepository(dataDir);
        SettingsRepository settingsRepo = new SettingsRepository(dataDir);

        DataSeeder.seedIfEmpty(userRepo, roomRepo, tenantRepo, billRepo, ticketRepo, settingsRepo);

        AuthService authService = new AuthService(userRepo);
        RoomService roomService = new RoomService(roomRepo, tenantRepo, authService);
        TenantService tenantService = new TenantService(tenantRepo, roomService, authService);
        BillingService billingService = new BillingService(billRepo, settingsRepo, tenantService, roomService, authService);
        MaintenanceService maintenanceService = new MaintenanceService(ticketRepo, roomService, authService);
        ReportService reportService = new ReportService(roomService, tenantService, billingService, maintenanceService, authService);

        AuthController authController = new AuthController(authService);
        RoomController roomController = new RoomController(roomService);
        TenantController tenantController = new TenantController(tenantService);
        BillingController billingController = new BillingController(billingService);
        MaintenanceController maintenanceController = new MaintenanceController(maintenanceService);
        DashboardController dashboardController = new DashboardController(reportService);

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(
                authController, roomController, tenantController,
                billingController, maintenanceController, dashboardController
            );
            loginFrame.setVisible(true);
        });
    }
}
