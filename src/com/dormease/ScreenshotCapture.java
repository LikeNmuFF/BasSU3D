package com.dormease;

import com.dormease.controller.*;
import com.dormease.model.Bill;
import com.dormease.model.PaymentReceipt;
import com.dormease.model.User;
import com.dormease.repository.*;
import com.dormease.service.*;
import com.dormease.view.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * Captures real Swing screenshots of all 6 DormEase views into screenshots/.
 */
public class ScreenshotCapture {
    public static void main(String[] args) throws Exception {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        Path outDir = Paths.get("screenshots");
        Files.createDirectories(outDir);
        Path tmpData = Files.createTempDirectory("dormease-shot-");

        try {
            UserRepository userRepo = new UserRepository(tmpData);
            RoomRepository roomRepo = new RoomRepository(tmpData);
            TenantRepository tenantRepo = new TenantRepository(tmpData);
            BillRepository billRepo = new BillRepository(tmpData);
            TicketRepository ticketRepo = new TicketRepository(tmpData);
            SettingsRepository settingsRepo = new SettingsRepository(tmpData);
            DataSeeder.seedIfEmpty(userRepo, roomRepo, tenantRepo, billRepo, ticketRepo, settingsRepo);

            AuthService authService = new AuthService(userRepo);
            RoomService roomService = new RoomService(roomRepo, tenantRepo, authService);
            TenantService tenantService = new TenantService(tenantRepo, roomService, authService);
            BillingService billingService = new BillingService(billRepo, settingsRepo, tenantService, roomService, authService);
            MaintenanceService maintenanceService = new MaintenanceService(ticketRepo, roomService, authService);
            ReportService reportService = new ReportService(roomService, tenantService, billingService, maintenanceService, authService);

            AuthController authCtrl = new AuthController(authService);
            RoomController roomCtrl = new RoomController(roomService);
            TenantController tenantCtrl = new TenantController(tenantService);
            BillingController billingCtrl = new BillingController(billingService);
            MaintenanceController maintCtrl = new MaintenanceController(maintenanceService);
            DashboardController dashCtrl = new DashboardController(reportService);

            SwingUtilities.invokeAndWait(() -> {
                try {
                    // 1. Login screen
                    LoginFrame login = new LoginFrame(authCtrl, roomCtrl, tenantCtrl, billingCtrl, maintCtrl, dashCtrl);
                    login.setSize(500, 610);
                    layoutRecursive(login.getContentPane(), 500, 610);
                    saveImage(renderComponent(login.getContentPane(), 500, 610), outDir.resolve("01_login.png"));
                    login.dispose();

                    // Sign in as Admin for operational views
                    User admin = authCtrl.login("admin", "admin123");
                    MainFrame frame = new MainFrame(admin, authCtrl, roomCtrl, tenantCtrl, billingCtrl, maintCtrl, dashCtrl);
                    frame.setSize(1280, 800);

                    // 2. Dashboard
                    frame.showView(MainFrame.VIEW_DASHBOARD);
                    layoutRecursive(frame.getContentPane(), 1280, 800);
                    saveImage(renderComponent(frame.getContentPane(), 1280, 800), outDir.resolve("02_dashboard.png"));

                    // 3. Rooms
                    frame.showView(MainFrame.VIEW_ROOMS);
                    layoutRecursive(frame.getContentPane(), 1280, 800);
                    saveImage(renderComponent(frame.getContentPane(), 1280, 800), outDir.resolve("03_rooms.png"));

                    // 4. Tenants
                    frame.showView(MainFrame.VIEW_TENANTS);
                    layoutRecursive(frame.getContentPane(), 1280, 800);
                    saveImage(renderComponent(frame.getContentPane(), 1280, 800), outDir.resolve("04_tenants.png"));

                    // 5. Billing
                    frame.showView(MainFrame.VIEW_BILLING);
                    layoutRecursive(frame.getContentPane(), 1280, 800);
                    saveImage(renderComponent(frame.getContentPane(), 1280, 800), outDir.resolve("05_billing.png"));

                    // 6. Maintenance + Printable Receipt composite
                    frame.showView(MainFrame.VIEW_MAINTENANCE);
                    layoutRecursive(frame.getContentPane(), 1280, 800);
                    BufferedImage maintImg = renderComponent(frame.getContentPane(), 1280, 800);

                    Bill sampleBill = billingCtrl.getBills("All", "Paid").get(0);
                    PaymentReceipt receipt = billingCtrl.buildReceipt(sampleBill);
                    ReceiptDialog receiptDlg = new ReceiptDialog(frame, receipt);
                    JPanel receiptPane = receiptDlg.buildContent();
                    layoutRecursive(receiptPane, 500, 640);
                    BufferedImage receiptImg = renderComponent(receiptPane, 500, 640);
                    receiptDlg.dispose();

                    BufferedImage combo = new BufferedImage(1280 + 20 + 500, 800, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = combo.createGraphics();
                    g2.setColor(Theme.canvas());
                    g2.fillRect(0, 0, combo.getWidth(), combo.getHeight());
                    g2.drawImage(maintImg, 0, 0, null);
                    g2.setColor(Theme.border());
                    g2.fillRect(1280, 0, 20, 800);
                    g2.setColor(Theme.canvas());
                    g2.fillRect(1281, 0, 18, 800);
                    g2.drawImage(receiptImg, 1300, 80, null);
                    g2.setColor(Theme.border());
                    g2.drawRect(1300, 80, 499, 639);
                    g2.dispose();
                    saveImage(combo, outDir.resolve("06_maintenance_receipt.png"));

                    frame.dispose();
                    System.out.println("PASS: Captured all 6 screenshots to " + outDir.toAbsolutePath());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } finally {
            Files.walk(tmpData).sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
    }

    private static void layoutRecursive(Container c, int w, int h) {
        c.setSize(w, h);
        c.addNotify();
        c.validate();
        doLayoutTree(c);
    }

    private static void doLayoutTree(Component comp) {
        if (comp instanceof Container) {
            Container c = (Container) comp;
            c.doLayout();
            for (Component child : c.getComponents()) {
                doLayoutTree(child);
            }
            c.validate();
        }
    }

    private static BufferedImage renderComponent(Component c, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        c.printAll(g2);
        g2.dispose();
        return img;
    }

    private static void saveImage(BufferedImage img, Path target) throws Exception {
        ImageIO.write(img, "png", target.toFile());
    }
}
