package com.dormease.view;

import com.dormease.controller.*;
import com.dormease.model.User;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Primary DormEase desktop workspace with a 240px flat sidebar and CardLayout module views.
 */
public class MainFrame extends JFrame {
    public static final String VIEW_DASHBOARD = "dashboard";
    public static final String VIEW_ROOMS = "rooms";
    public static final String VIEW_TENANTS = "tenants";
    public static final String VIEW_BILLING = "billing";
    public static final String VIEW_MAINTENANCE = "maintenance";
    public static final String VIEW_SETTINGS = "settings";

    private final User currentUser;
    private final AuthController authController;
    private final RoomController roomController;
    private final TenantController tenantController;
    private final BillingController billingController;
    private final MaintenanceController maintenanceController;
    private final DashboardController dashboardController;

    private CardLayout cardLayout;
    private JPanel cards;
    private String activeView = VIEW_DASHBOARD;
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private RoomPanel roomPanel;
    private TenantPanel tenantPanel;
    private BillingPanel billingPanel;
    private MaintenancePanel maintenancePanel;
    private SettingsPanel settingsPanel;

    public MainFrame(User currentUser, AuthController authController, RoomController roomController,
                     TenantController tenantController, BillingController billingController,
                     MaintenanceController maintenanceController, DashboardController dashboardController) {
        super("DormEase — Boarding House & Dormitory Management");
        this.currentUser = currentUser;
        this.authController = authController;
        this.roomController = roomController;
        this.tenantController = tenantController;
        this.billingController = billingController;
        this.maintenanceController = maintenanceController;
        this.dashboardController = dashboardController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        rebuildContent();
    }

    private void rebuildContent() {
        navButtons.clear();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.canvas());

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setPreferredSize(new Dimension(252, 0));
        sidebar.setBackground(Theme.sidebar());
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.border()),
            new EmptyBorder(20, 14, 16, 14)
        ));

        // Brand header
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        UiComponents.RoundedPanel logo = new UiComponents.RoundedPanel(10, Theme.accentSoft(), null);
        logo.setLayout(new GridBagLayout());
        logo.setPreferredSize(new Dimension(38, 38));
        logo.add(new JLabel(UiIcons.get(UiIcons.Kind.HOME, 20, Theme.accent())));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel appName = new JLabel("DormEase");
        appName.setFont(Theme.heading());
        appName.setForeground(Theme.textPrimary());
        appName.setBorder(new EmptyBorder(0, 0, 0, 10));
        JLabel appSub = new JLabel("Management System");
        appSub.setFont(Theme.font(Font.PLAIN, 11));
        appSub.setForeground(Theme.textSecondary());
        appSub.setBorder(new EmptyBorder(0, 0, 0, 10));
        brandText.add(appName);
        brandText.add(appSub);
        brand.add(logo);
        brand.add(brandText);

        // Nav stack
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        addNav(navList, VIEW_DASHBOARD, "Dashboard", UiIcons.Kind.DASHBOARD);
        addNav(navList, VIEW_ROOMS, "Rooms & Beds", UiIcons.Kind.ROOMS);
        addNav(navList, VIEW_TENANTS, "Tenants", UiIcons.Kind.TENANTS);
        addNav(navList, VIEW_BILLING, "Billing & Receipts", UiIcons.Kind.BILLING);
        addNav(navList, VIEW_MAINTENANCE, "Maintenance", UiIcons.Kind.MAINTENANCE);
        navList.add(Box.createVerticalStrut(12));
        addNav(navList, VIEW_SETTINGS, "Settings", UiIcons.Kind.SETTINGS);

        // Bottom user profile + theme toggle + sign out
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        UiComponents.RoundedPanel userBox = new UiComponents.RoundedPanel(10, Theme.surfaceSubtle(), Theme.border());
        userBox.setLayout(new BorderLayout(8, 0));
        userBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        userBox.add(new JLabel(UiIcons.get(UiIcons.Kind.USER, 18, Theme.accent())), BorderLayout.WEST);
        JPanel uInfo = new JPanel();
        uInfo.setOpaque(false);
        uInfo.setLayout(new BoxLayout(uInfo, BoxLayout.Y_AXIS));
        JLabel uName = new JLabel(currentUser.getFullName());
        uName.setFont(Theme.bodyBold());
        uName.setForeground(Theme.textPrimary());
        uName.setBorder(new EmptyBorder(0, 0, 0, 10));
        JLabel uRole = new JLabel(currentUser.isAdmin() ? "Administrator" : "Caretaker");
        uRole.setFont(Theme.font(Font.PLAIN, 11));
        uRole.setForeground(Theme.textSecondary());
        uRole.setBorder(new EmptyBorder(0, 0, 0, 10));
        uInfo.add(uName);
        uInfo.add(uRole);
        userBox.add(uInfo, BorderLayout.CENTER);

        UiComponents.ActionButton themeBtn = new UiComponents.ActionButton(
            Theme.isDark() ? "Light Mode" : "Dark Mode", UiComponents.ButtonStyle.SECONDARY);
        themeBtn.setIcon(UiIcons.get(Theme.isDark() ? UiIcons.Kind.SUN : UiIcons.Kind.MOON, 15, Theme.textPrimary()));
        themeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        themeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeBtn.addActionListener(e -> {
            Theme.toggleDark();
            rebuildContent();
            revalidate();
            repaint();
        });

        UiComponents.ActionButton logoutBtn = new UiComponents.ActionButton("Sign Out", UiComponents.ButtonStyle.SECONDARY);
        logoutBtn.setIcon(UiIcons.get(UiIcons.Kind.LOGOUT, 15, Theme.textPrimary()));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            authController.logout();
            new LoginFrame(authController, roomController, tenantController,
                billingController, maintenanceController, dashboardController).setVisible(true);
            dispose();
        });

        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(userBox);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(themeBtn);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(logoutBtn);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        // Main CardLayout workspace
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(Theme.canvas());

        Runnable refreshAll = this::refreshAllViews;
        dashboardPanel = new DashboardPanel(authController, dashboardController, roomController, maintenanceController);
        roomPanel = new RoomPanel(authController, roomController, refreshAll);
        tenantPanel = new TenantPanel(authController, tenantController, roomController, refreshAll);
        billingPanel = new BillingPanel(authController, billingController, tenantController, roomController, refreshAll);
        maintenancePanel = new MaintenancePanel(authController, maintenanceController, roomController, tenantController, refreshAll);
        settingsPanel = new SettingsPanel(authController, billingController);

        cards.add(dashboardPanel, VIEW_DASHBOARD);
        cards.add(roomPanel, VIEW_ROOMS);
        cards.add(tenantPanel, VIEW_TENANTS);
        cards.add(billingPanel, VIEW_BILLING);
        cards.add(maintenancePanel, VIEW_MAINTENANCE);
        cards.add(settingsPanel, VIEW_SETTINGS);

        root.add(sidebar, BorderLayout.WEST);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);
        showView(activeView);
    }

    private void addNav(JPanel parent, String key, String label, UiIcons.Kind icon) {
        NavButton btn = new NavButton(label, icon);
        btn.addActionListener(e -> showView(key));
        navButtons.put(key, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(4));
    }

    public void showView(String key) {
        activeView = key;
        cardLayout.show(cards, key);
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }
        refreshView(key);
    }

    public MaintenancePanel getMaintenancePanel() {
        return maintenancePanel;
    }

    public BillingPanel getBillingPanel() {
        return billingPanel;
    }

    private void refreshView(String key) {
        if (VIEW_DASHBOARD.equals(key)) {
            dashboardPanel.refresh();
        } else if (VIEW_ROOMS.equals(key)) {
            roomPanel.refresh();
        } else if (VIEW_TENANTS.equals(key)) {
            tenantPanel.refresh();
        } else if (VIEW_BILLING.equals(key)) {
            billingPanel.refresh();
        } else if (VIEW_MAINTENANCE.equals(key)) {
            maintenancePanel.refresh();
        } else if (VIEW_SETTINGS.equals(key)) {
            settingsPanel.refresh();
        }
    }

    private void refreshAllViews() {
        dashboardPanel.refresh();
        roomPanel.refresh();
        tenantPanel.refresh();
        billingPanel.refresh();
        maintenancePanel.refresh();
        settingsPanel.refresh();
    }

    private static final class NavButton extends JButton {
        private final UiIcons.Kind iconKind;
        private boolean active;

        NavButton(String text, UiIcons.Kind iconKind) {
            super(text);
            this.iconKind = iconKind;
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setFont(Theme.bodyBold());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.MIN_TAP_HEIGHT));
            setPreferredSize(new Dimension(212, Theme.MIN_TAP_HEIGHT));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setActive(false);
        }

        void setActive(boolean active) {
            this.active = active;
            Color fg = active ? Theme.accent() : Theme.textPrimary();
            setForeground(fg);
            setIcon(UiIcons.get(iconKind, 18, active ? Theme.accent() : Theme.textSecondary()));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active || getModel().isRollover()) {
                g2.setColor(active ? Theme.accentSoft() : Theme.surfaceSubtle());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
