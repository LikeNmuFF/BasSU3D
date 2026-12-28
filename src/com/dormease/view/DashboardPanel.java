package com.dormease.view;

import com.dormease.controller.*;
import com.dormease.model.MaintenanceTicket;
import com.dormease.model.Room;
import com.dormease.service.ReportService;
import com.dormease.util.DateUtil;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.nio.file.Path;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Operational & financial dashboard with live KPI cards, room snapshot, and urgent tickets.
 */
public class DashboardPanel extends JPanel {
    private final AuthController authController;
    private final DashboardController dashboardController;
    private final RoomController roomController;
    private final MaintenanceController maintenanceController;

    private JPanel kpiGrid;
    private DefaultTableModel roomModel;
    private DefaultTableModel ticketModel;

    public DashboardPanel(AuthController authController, DashboardController dashboardController,
                          RoomController roomController, MaintenanceController maintenanceController) {
        this.authController = authController;
        this.dashboardController = dashboardController;
        this.roomController = roomController;
        this.maintenanceController = maintenanceController;
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.canvas());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        if (authController.isAdmin()) {
            UiComponents.ActionButton exportBtn = new UiComponents.ActionButton(
                "Export Billing CSV", UiComponents.ButtonStyle.PRIMARY);
            exportBtn.setIcon(UiIcons.get(UiIcons.Kind.EXPORT, 16, Color.WHITE));
            exportBtn.addActionListener(e -> exportCsv());
            actions.add(exportBtn);
        } else {
            JLabel roleNote = new JLabel("Occupancy & Daily Totals View");
            roleNote.setFont(Theme.caption());
            roleNote.setForeground(Theme.textSecondary());
            actions.add(roleNote);
        }

        String subtitle = authController.isAdmin()
            ? "Live occupancy, monthly income, balances, and open maintenance issues."
            : "Live occupancy summary, daily payment totals, and urgent repairs.";
        add(UiComponents.pageHeader("Dashboard", subtitle, actions), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);

        kpiGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 128));
        body.add(kpiGrid, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 16));
        tables.setOpaque(false);

        // Room occupancy card
        UiComponents.RoundedPanel roomCard = new UiComponents.RoundedPanel(
            Theme.RADIUS_CARD, Theme.card(), Theme.border());
        roomCard.setLayout(new BorderLayout(0, 8));
        roomCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel roomTitle = new JLabel("Room Occupancy Overview");
        roomTitle.setFont(Theme.subheading());
        roomTitle.setForeground(Theme.textPrimary());
        roomModel = new DefaultTableModel(new String[]{"Room", "Type", "Beds", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable roomTable = UiComponents.createStyledTable(roomModel);
        roomTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        roomTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        roomTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        roomTable.getColumnModel().getColumn(2).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.CENTER, true));
        roomTable.getColumnModel().getColumn(3).setPreferredWidth(145);
        roomTable.getColumnModel().getColumn(3).setCellRenderer(new UiComponents.StatusBadgeRenderer());
        roomCard.add(roomTitle, BorderLayout.NORTH);
        roomCard.add(UiComponents.wrapTable(roomTable), BorderLayout.CENTER);

        // Urgent maintenance card
        UiComponents.RoundedPanel ticketCard = new UiComponents.RoundedPanel(
            Theme.RADIUS_CARD, Theme.card(), Theme.border());
        ticketCard.setLayout(new BorderLayout(0, 8));
        ticketCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel ticketTitle = new JLabel("Active Maintenance Requests");
        ticketTitle.setFont(Theme.subheading());
        ticketTitle.setForeground(Theme.textPrimary());
        ticketModel = new DefaultTableModel(new String[]{"Ticket", "Room", "Issue", "Priority", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable ticketTable = UiComponents.createStyledTable(ticketModel);
        ticketTable.getColumnModel().getColumn(0).setPreferredWidth(78);
        ticketTable.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        ticketTable.getColumnModel().getColumn(1).setPreferredWidth(58);
        ticketTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        ticketTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        ticketTable.getColumnModel().getColumn(3).setCellRenderer(new UiComponents.StatusBadgeRenderer());
        ticketTable.getColumnModel().getColumn(4).setPreferredWidth(105);
        ticketTable.getColumnModel().getColumn(4).setCellRenderer(new UiComponents.StatusBadgeRenderer());
        ticketCard.add(ticketTitle, BorderLayout.NORTH);
        ticketCard.add(UiComponents.wrapTable(ticketTable), BorderLayout.CENTER);

        tables.add(roomCard);
        tables.add(ticketCard);
        body.add(tables, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    public void refresh() {
        ReportService.DashboardSummary s = dashboardController.getSummary();
        kpiGrid.removeAll();
        kpiGrid.add(UiComponents.kpiCard(
            "Occupancy Rate",
            String.format("%.0f%%", s.occupancyRate),
            s.occupiedBeds + " occupied / " + s.availableBeds + " available beds",
            UiIcons.Kind.ROOMS, Theme.accent()
        ));
        kpiGrid.add(UiComponents.kpiCard(
            "Active Tenants",
            String.valueOf(s.activeTenants),
            s.expiringTenants + " contract(s) expiring within 30d",
            UiIcons.Kind.TENANTS, Theme.greenFg()
        ));
        if (authController.isAdmin()) {
            kpiGrid.add(UiComponents.kpiCard(
                "Monthly Collections",
                ReceiptPrinter.money(s.monthlyCollections),
                "Outstanding: " + ReceiptPrinter.money(s.outstandingBalances),
                UiIcons.Kind.BILLING, Theme.accent()
            ));
        } else {
            kpiGrid.add(UiComponents.kpiCard(
                "Today's Collections",
                ReceiptPrinter.money(s.dailyCollections),
                "Daily payments recorded today",
                UiIcons.Kind.BILLING, Theme.accent()
            ));
        }
        kpiGrid.add(UiComponents.kpiCard(
            "Open Tickets",
            String.valueOf(s.openTickets),
            s.highPriorityOpen + " high-priority pending",
            UiIcons.Kind.MAINTENANCE, s.highPriorityOpen > 0 ? Theme.redFg() : Theme.amberFg()
        ));
        kpiGrid.revalidate();
        kpiGrid.repaint();

        roomModel.setRowCount(0);
        for (Room r : roomController.getActiveRooms()) {
            int occ = roomController.getOccupiedCount(r.getId());
            roomModel.addRow(new Object[]{
                "Room " + r.getRoomNumber(), r.getType(),
                occ + " / " + r.getCapacity(), r.getStatus()
            });
        }

        ticketModel.setRowCount(0);
        List<MaintenanceTicket> tickets = maintenanceController.getTickets("All", "All");
        for (MaintenanceTicket t : tickets) {
            if (MaintenanceTicket.STATUS_RESOLVED.equals(t.getStatus())) {
                continue;
            }
            Room r = roomController.getRoomById(t.getRoomId());
            String rNo = r == null ? t.getRoomId() : r.getRoomNumber();
            ticketModel.addRow(new Object[]{
                t.getId(), rNo, t.getCategory() + " (" + DateUtil.formatDisplay(t.getDateLogged()).substring(0, 6) + ")",
                t.getPriority(), t.getStatus()
            });
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("DormEase_Billing_" + DateUtil.currentMonth() + ".csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path target = chooser.getSelectedFile().toPath();
                dashboardController.exportBillingCsv(target);
                UiComponents.showInfo(this, "Billing report exported to:\n" + target);
            } catch (Exception ex) {
                UiComponents.showError(this, ex.getMessage());
            }
        }
    }
}
