package com.dormease.view;

import com.dormease.controller.AuthController;
import com.dormease.controller.RoomController;
import com.dormease.controller.TenantController;
import com.dormease.model.Room;
import com.dormease.model.Tenant;
import com.dormease.service.TenantService;
import com.dormease.util.DateUtil;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Tenant Registry & Contract Management screen with expiring-contract highlights.
 */
public class TenantPanel extends JPanel {
    private final AuthController authController;
    private final TenantController tenantController;
    private final RoomController roomController;
    private final Runnable onDataChanged;

    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private DefaultTableModel model;
    private JTable table;
    private List<Tenant> currentRows;

    public TenantPanel(AuthController authController, TenantController tenantController,
                       RoomController roomController, Runnable onDataChanged) {
        this.authController = authController;
        this.tenantController = tenantController;
        this.roomController = roomController;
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

        UiComponents.ActionButton regBtn = new UiComponents.ActionButton("Register Tenant", UiComponents.ButtonStyle.PRIMARY);
        regBtn.setIcon(UiIcons.get(UiIcons.Kind.PLUS, 16, Color.WHITE));
        regBtn.addActionListener(e -> openTenantDialog(null));

        UiComponents.ActionButton editBtn = new UiComponents.ActionButton(
            authController.isAdmin() ? "Edit Profile" : "Update Contact", UiComponents.ButtonStyle.SECONDARY);
        editBtn.addActionListener(e -> editSelected());

        actions.add(editBtn);
        if (authController.isAdmin()) {
            UiComponents.ActionButton renewBtn = new UiComponents.ActionButton("Renew Contract", UiComponents.ButtonStyle.SECONDARY);
            renewBtn.addActionListener(e -> renewSelected());
            UiComponents.ActionButton moveOutBtn = new UiComponents.ActionButton("Move Out", UiComponents.ButtonStyle.DANGER);
            moveOutBtn.addActionListener(e -> moveOutSelected());
            actions.add(renewBtn);
            actions.add(moveOutBtn);
        }
        actions.add(regBtn);

        add(UiComponents.pageHeader(
            "Tenants & Contracts",
            "Profiles, emergency contacts, room assignments, and contract expiry alerts.",
            actions
        ), BorderLayout.NORTH);

        UiComponents.RoundedPanel card = new UiComponents.RoundedPanel(Theme.RADIUS_CARD, Theme.card(), Theme.border());
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        searchField = UiComponents.createTextField(24);
        searchField.putClientProperty("JTextField.placeholderText", "Search tenant name, ID, contact, or room...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel fLbl = new JLabel("Filter:");
        fLbl.setFont(Theme.caption());
        fLbl.setForeground(Theme.textSecondary());
        filterCombo = new JComboBox<>(new String[]{"All", "Active", "Expiring Soon", "Moved Out"});
        UiComponents.styleCombo(filterCombo);
        filterCombo.addActionListener(e -> refresh());
        right.add(fLbl);
        right.add(filterCombo);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{
            "ID", "Full Name", "Contact", "Room / Bed", "Contract End", "Deposit", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UiComponents.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(76);
        table.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(1).setPreferredWidth(165);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(6).setPreferredWidth(125);
        table.getColumnModel().getColumn(6).setCellRenderer(new UiComponents.StatusBadgeRenderer());

        card.add(toolbar, BorderLayout.NORTH);
        card.add(UiComponents.wrapTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        currentRows = tenantController.getTenants(searchField.getText(), (String) filterCombo.getSelectedItem());
        LocalDate today = LocalDate.now();
        model.setRowCount(0);
        for (Tenant t : currentRows) {
            Room r = roomController.getRoomById(t.getRoomId());
            String roomLabel = (r == null ? t.getRoomId() : "Rm " + r.getRoomNumber()) + " / " + t.getBedLabel();
            String badge = t.getStatus();
            if (t.isActive()) {
                if (DateUtil.isExpired(t.getContractEndDate(), today)) {
                    badge = "Expired";
                } else if (DateUtil.isExpiringWithin(t.getContractEndDate(), today, TenantService.EXPIRING_DAYS_THRESHOLD)) {
                    badge = "Expiring Soon";
                }
            }
            model.addRow(new Object[]{
                t.getId(), t.getFullName(), t.getContactNumber(), roomLabel,
                DateUtil.formatDisplay(t.getContractEndDate()),
                ReceiptPrinter.money(t.getSecurityDeposit()), badge
            });
        }
    }

    private Tenant selectedTenant() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            UiComponents.showError(this, "Please select a tenant row first.");
            return null;
        }
        return currentRows.get(row);
    }

    private void editSelected() {
        Tenant t = selectedTenant();
        if (t != null) {
            openTenantDialog(t);
        }
    }

    private void renewSelected() {
        Tenant t = selectedTenant();
        if (t == null) {
            return;
        }
        String suggested = DateUtil.format(
            (t.getContractEndDate() != null && t.getContractEndDate().isAfter(LocalDate.now())
                ? t.getContractEndDate() : LocalDate.now()).plusMonths(6));
        String input = JOptionPane.showInputDialog(this,
            "Enter new contract end date (YYYY-MM-DD) for " + t.getFullName() + ":", suggested);
        if (input != null && !input.trim().isEmpty()) {
            try {
                tenantController.renewContract(t.getId(), input);
                refresh();
                onDataChanged.run();
                UiComponents.showInfo(this, "Contract renewed until " + input.trim() + ".");
            } catch (Exception ex) {
                UiComponents.showError(this, ex.getMessage());
            }
        }
    }

    private void moveOutSelected() {
        Tenant t = selectedTenant();
        if (t == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Mark " + t.getFullName() + " as Moved Out and free their assigned bed slot immediately?",
            "Confirm Move-Out", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                tenantController.moveOutTenant(t.getId());
                refresh();
                onDataChanged.run();
            } catch (Exception ex) {
                UiComponents.showError(this, ex.getMessage());
            }
        }
    }

    private void openTenantDialog(Tenant existing) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        boolean isAdmin = authController.isAdmin();
        boolean restrictToContact = existing != null && !isAdmin;

        JDialog dialog = new JDialog(owner, existing == null ? "Register Tenant" : "Edit Tenant — " + existing.getFullName(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField nameField = UiComponents.createTextField(20);
        JTextField contactField = UiComponents.createTextField(20);
        JTextField emergField = UiComponents.createTextField(20);
        JComboBox<Room> roomBox = new JComboBox<>();
        UiComponents.styleCombo(roomBox);
        for (Room r : roomController.getActiveRooms()) {
            roomBox.addItem(r);
        }
        JTextField bedField = UiComponents.createTextField(20);
        bedField.setText("Bed A");
        JTextField moveInField = UiComponents.createTextField(20);
        moveInField.setText(DateUtil.format(LocalDate.now()));
        JTextField endField = UiComponents.createTextField(20);
        endField.setText(DateUtil.format(LocalDate.now().plusMonths(6)));
        JTextField depositField = UiComponents.createTextField(20);
        depositField.setText("4500.00");

        if (existing != null) {
            nameField.setText(existing.getFullName());
            contactField.setText(existing.getContactNumber());
            emergField.setText(existing.getEmergencyContact());
            bedField.setText(existing.getBedLabel());
            moveInField.setText(DateUtil.format(existing.getMoveInDate()));
            endField.setText(DateUtil.format(existing.getContractEndDate()));
            depositField.setText(String.format("%.2f", existing.getSecurityDeposit()));
            for (int i = 0; i < roomBox.getItemCount(); i++) {
                if (roomBox.getItemAt(i).getId().equals(existing.getRoomId())) {
                    roomBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (restrictToContact) {
            nameField.setEnabled(false);
            roomBox.setEnabled(false);
            bedField.setEnabled(false);
            moveInField.setEnabled(false);
            endField.setEnabled(false);
            depositField.setEnabled(false);
        }

        UiComponents.addFormRow(form, gbc, 0, "Full Name *", nameField);
        UiComponents.addFormRow(form, gbc, 1, "Contact Number *", contactField);
        UiComponents.addFormRow(form, gbc, 2, "Emergency Contact *", emergField);
        UiComponents.addFormRow(form, gbc, 3, "Assign Room *", roomBox);
        UiComponents.addFormRow(form, gbc, 4, "Bed Label *", bedField);
        UiComponents.addFormRow(form, gbc, 5, "Move-In (YYYY-MM-DD) *", moveInField);
        UiComponents.addFormRow(form, gbc, 6, "Contract End (YYYY-MM-DD) *", endField);
        UiComponents.addFormRow(form, gbc, 7, "Security Deposit (PHP) *", depositField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton save = new UiComponents.ActionButton("Save Tenant", UiComponents.ButtonStyle.PRIMARY);
        save.addActionListener(e -> {
            try {
                Room selectedRoom = (Room) roomBox.getSelectedItem();
                if (selectedRoom == null) {
                    throw new IllegalArgumentException("Please select a room.");
                }
                if (existing == null) {
                    tenantController.registerTenant(nameField.getText(), contactField.getText(), emergField.getText(),
                        selectedRoom.getId(), bedField.getText(), moveInField.getText(), endField.getText(), depositField.getText());
                } else {
                    tenantController.updateTenant(existing.getId(), nameField.getText(), contactField.getText(), emergField.getText(),
                        selectedRoom.getId(), bedField.getText(), moveInField.getText(), endField.getText(), depositField.getText());
                }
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
        dialog.setMinimumSize(new Dimension(480, 440));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
