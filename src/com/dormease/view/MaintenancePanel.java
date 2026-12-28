package com.dormease.view;

import com.dormease.controller.*;
import com.dormease.model.MaintenanceTicket;
import com.dormease.model.Room;
import com.dormease.model.Tenant;
import com.dormease.util.DateUtil;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Maintenance Request Tracker screen with priority/status filtering and ticket lifecycle dialogs.
 */
public class MaintenancePanel extends JPanel {
    private final AuthController authController;
    private final MaintenanceController maintenanceController;
    private final RoomController roomController;
    private final TenantController tenantController;
    private final Runnable onDataChanged;

    private JComboBox<String> statusCombo;
    private JComboBox<String> priorityCombo;
    private JLabel costSummaryLbl;
    private DefaultTableModel model;
    private JTable table;
    private List<MaintenanceTicket> currentRows;

    public MaintenancePanel(AuthController authController, MaintenanceController maintenanceController,
                            RoomController roomController, TenantController tenantController,
                            Runnable onDataChanged) {
        this.authController = authController;
        this.maintenanceController = maintenanceController;
        this.roomController = roomController;
        this.tenantController = tenantController;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.canvas());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        UiComponents.ActionButton updateBtn = new UiComponents.ActionButton("Update Status", UiComponents.ButtonStyle.SECONDARY);
        updateBtn.addActionListener(e -> openUpdateDialog());
        UiComponents.ActionButton addBtn = new UiComponents.ActionButton("Log Ticket", UiComponents.ButtonStyle.PRIMARY);
        addBtn.setIcon(UiIcons.get(UiIcons.Kind.PLUS, 16, Color.WHITE));
        addBtn.addActionListener(e -> openLogDialog());

        actions.add(updateBtn);
        actions.add(addBtn);

        add(UiComponents.pageHeader(
            "Maintenance Tracker",
            "Log repair issues, track priority, and advance tickets from Open to Resolved.",
            actions
        ), BorderLayout.NORTH);

        UiComponents.RoundedPanel card = new UiComponents.RoundedPanel(Theme.RADIUS_CARD, Theme.card(), Theme.border());
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JLabel sLbl = new JLabel("Status:");
        sLbl.setFont(Theme.caption());
        sLbl.setForeground(Theme.textSecondary());
        statusCombo = new JComboBox<>(new String[]{
            "All", MaintenanceTicket.STATUS_OPEN, MaintenanceTicket.STATUS_IN_PROGRESS, MaintenanceTicket.STATUS_RESOLVED
        });
        UiComponents.styleCombo(statusCombo);
        statusCombo.addActionListener(e -> refresh());

        JLabel pLbl = new JLabel("Priority:");
        pLbl.setFont(Theme.caption());
        pLbl.setForeground(Theme.textSecondary());
        priorityCombo = new JComboBox<>(new String[]{
            "All", MaintenanceTicket.PRIORITY_HIGH, MaintenanceTicket.PRIORITY_MEDIUM, MaintenanceTicket.PRIORITY_LOW
        });
        UiComponents.styleCombo(priorityCombo);
        priorityCombo.addActionListener(e -> refresh());

        filters.add(sLbl);
        filters.add(statusCombo);
        filters.add(Box.createHorizontalStrut(8));
        filters.add(pLbl);
        filters.add(priorityCombo);

        costSummaryLbl = new JLabel("");
        costSummaryLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        costSummaryLbl.setFont(Theme.font(Font.BOLD, 12));
        costSummaryLbl.setForeground(Theme.textSecondary());
        costSummaryLbl.setBorder(new EmptyBorder(0, 16, 0, 8));

        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(costSummaryLbl, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{
            "Ticket", "Room", "Category", "Notes", "Date Logged", "Cost", "Priority", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UiComponents.createStyledTable(model);
        int[] widths = {78, 56, 88, 224, 104, 112, 86, 116};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(5).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(6).setCellRenderer(new UiComponents.StatusBadgeRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new UiComponents.StatusBadgeRenderer());

        card.add(toolbar, BorderLayout.NORTH);
        card.add(UiComponents.wrapTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        currentRows = maintenanceController.getTickets(
            (String) statusCombo.getSelectedItem(), (String) priorityCombo.getSelectedItem());
        model.setRowCount(0);
        for (MaintenanceTicket t : currentRows) {
            Room r = roomController.getRoomById(t.getRoomId());
            model.addRow(new Object[]{
                t.getId(),
                r == null ? t.getRoomId() : r.getRoomNumber(),
                t.getCategory(),
                t.getNotes(),
                DateUtil.formatDisplay(t.getDateLogged()),
                authController.isAdmin() ? ReceiptPrinter.money(t.getRepairCost()) : "—",
                t.getPriority(),
                t.getStatus()
            });
        }
        if (authController.isAdmin()) {
            costSummaryLbl.setText("Total Repair Cost: " + ReceiptPrinter.money(maintenanceController.getTotalRepairCost()));
        } else {
            costSummaryLbl.setText("Showing " + currentRows.size() + " ticket(s)");
        }
    }

    private MaintenanceTicket selectedTicket() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            UiComponents.showError(this, "Please select a maintenance ticket first.");
            return null;
        }
        return currentRows.get(row);
    }

    private void openLogDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Log Maintenance Ticket", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JComboBox<Room> roomBox = new JComboBox<>();
        UiComponents.styleCombo(roomBox);
        for (Room r : roomController.getActiveRooms()) {
            roomBox.addItem(r);
        }

        JComboBox<String> tenantBox = new JComboBox<>();
        UiComponents.styleCombo(tenantBox);
        tenantBox.addItem("None / General Area");
        List<Tenant> activeTenants = tenantController.getActiveTenants();
        for (Tenant t : activeTenants) {
            tenantBox.addItem(t.getId() + " — " + t.getFullName());
        }

        JComboBox<String> catBox = new JComboBox<>(new String[]{
            "Plumbing", "Electrical", "Furniture", "Security", "Appliance", "General"
        });
        UiComponents.styleCombo(catBox);

        JComboBox<String> prioBox = new JComboBox<>(new String[]{
            MaintenanceTicket.PRIORITY_HIGH, MaintenanceTicket.PRIORITY_MEDIUM, MaintenanceTicket.PRIORITY_LOW
        });
        UiComponents.styleCombo(prioBox);

        JTextField notesField = UiComponents.createTextField(22);
        JTextField costField = UiComponents.createTextField(16);
        costField.setText("0.00");
        costField.setEnabled(authController.isAdmin());

        UiComponents.addFormRow(form, gbc, 0, "Room *", roomBox);
        UiComponents.addFormRow(form, gbc, 1, "Reported By", tenantBox);
        UiComponents.addFormRow(form, gbc, 2, "Category *", catBox);
        UiComponents.addFormRow(form, gbc, 3, "Priority *", prioBox);
        UiComponents.addFormRow(form, gbc, 4, "Issue Notes *", notesField);
        if (authController.isAdmin()) {
            UiComponents.addFormRow(form, gbc, 5, "Est. Cost (PHP)", costField);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton save = new UiComponents.ActionButton("Create Ticket", UiComponents.ButtonStyle.PRIMARY);
        save.addActionListener(e -> {
            try {
                Room room = (Room) roomBox.getSelectedItem();
                if (room == null) {
                    throw new IllegalArgumentException("Please select a room.");
                }
                String tenantId = tenantBox.getSelectedIndex() == 0
                    ? "" : activeTenants.get(tenantBox.getSelectedIndex() - 1).getId();
                maintenanceController.logTicket(room.getId(), tenantId, (String) catBox.getSelectedItem(),
                    (String) prioBox.getSelectedItem(), notesField.getText(), costField.getText());
                refresh();
                onDataChanged.run();
                dialog.dispose();
            } catch (Exception ex) {
                UiComponents.showError(dialog, ex.getMessage());
            }
        });
        btns.add(cancel);
        btns.add(save);

        root.add(form, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, 360));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void openUpdateDialog() {
        MaintenanceTicket ticket = selectedTicket();
        if (ticket == null) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Update Ticket — " + ticket.getId(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{
            MaintenanceTicket.STATUS_OPEN, MaintenanceTicket.STATUS_IN_PROGRESS, MaintenanceTicket.STATUS_RESOLVED
        });
        UiComponents.styleCombo(statusBox);
        statusBox.setSelectedItem(ticket.getStatus());

        JTextField notesField = UiComponents.createTextField(22);
        notesField.setText(ticket.getNotes());

        JTextField costField = UiComponents.createTextField(16);
        costField.setText(String.format("%.2f", ticket.getRepairCost()));

        UiComponents.addFormRow(form, gbc, 0, "Workflow Status *", statusBox);
        UiComponents.addFormRow(form, gbc, 1, "Caretaker Notes *", notesField);
        if (authController.isAdmin()) {
            UiComponents.addFormRow(form, gbc, 2, "Repair Cost (PHP)", costField);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton save = new UiComponents.ActionButton("Save Update", UiComponents.ButtonStyle.PRIMARY);
        save.addActionListener(e -> {
            try {
                maintenanceController.updateTicket(ticket.getId(), (String) statusBox.getSelectedItem(),
                    notesField.getText(), costField.getText());
                refresh();
                onDataChanged.run();
                dialog.dispose();
            } catch (Exception ex) {
                UiComponents.showError(dialog, ex.getMessage());
            }
        });
        btns.add(cancel);
        btns.add(save);

        root.add(form, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, 260));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
