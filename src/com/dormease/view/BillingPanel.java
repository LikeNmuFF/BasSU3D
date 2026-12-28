package com.dormease.view;

import com.dormease.controller.*;
import com.dormease.model.Bill;
import com.dormease.model.PaymentReceipt;
import com.dormease.model.Room;
import com.dormease.model.SystemSettings;
import com.dormease.model.Tenant;
import com.dormease.util.DateUtil;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Rent, Utility Billing & Late Fee Calculator screen with payments and receipt preview.
 */
public class BillingPanel extends JPanel {
    private final AuthController authController;
    private final BillingController billingController;
    private final TenantController tenantController;
    private final RoomController roomController;
    private final Runnable onDataChanged;

    private JComboBox<String> monthCombo;
    private JComboBox<String> statusCombo;
    private DefaultTableModel model;
    private JTable table;
    private JLabel summaryLbl;
    private List<Bill> currentRows;

    public BillingPanel(AuthController authController, BillingController billingController,
                        TenantController tenantController, RoomController roomController,
                        Runnable onDataChanged) {
        this.authController = authController;
        this.billingController = billingController;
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

        UiComponents.ActionButton receiptBtn = new UiComponents.ActionButton("Preview Receipt", UiComponents.ButtonStyle.SECONDARY);
        receiptBtn.setIcon(UiIcons.get(UiIcons.Kind.PRINT, 16, Theme.textPrimary()));
        receiptBtn.addActionListener(e -> previewSelectedReceipt());

        UiComponents.ActionButton payBtn = new UiComponents.ActionButton("Record Payment", UiComponents.ButtonStyle.SECONDARY);
        payBtn.addActionListener(e -> openPaymentDialog());

        UiComponents.ActionButton genBtn = new UiComponents.ActionButton("Generate Bills", UiComponents.ButtonStyle.PRIMARY);
        genBtn.setIcon(UiIcons.get(UiIcons.Kind.PLUS, 16, Color.WHITE));
        genBtn.addActionListener(e -> openGenerateDialog());

        actions.add(receiptBtn);
        if (authController.isAdmin()) {
            UiComponents.ActionButton waiveBtn = new UiComponents.ActionButton("Late Fee", UiComponents.ButtonStyle.SECONDARY);
            waiveBtn.addActionListener(e -> openLateFeeDialog());
            actions.add(waiveBtn);
        }
        actions.add(payBtn);
        actions.add(genBtn);

        add(UiComponents.pageHeader(
            "Billing & Receipts",
            "Monthly rent, utilities, late fees, and payments.",
            actions
        ), BorderLayout.NORTH);

        UiComponents.RoundedPanel card = new UiComponents.RoundedPanel(Theme.RADIUS_CARD, Theme.card(), Theme.border());
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JLabel mLbl = new JLabel("Month:");
        mLbl.setFont(Theme.caption());
        mLbl.setForeground(Theme.textSecondary());
        monthCombo = new JComboBox<>(new String[]{"All"});
        UiComponents.styleCombo(monthCombo);
        monthCombo.addActionListener(e -> reloadRowsOnly());

        JLabel sLbl = new JLabel("Status:");
        sLbl.setFont(Theme.caption());
        sLbl.setForeground(Theme.textSecondary());
        statusCombo = new JComboBox<>(new String[]{"All", Bill.STATUS_UNPAID, Bill.STATUS_PARTIAL, Bill.STATUS_PAID});
        UiComponents.styleCombo(statusCombo);
        statusCombo.addActionListener(e -> reloadRowsOnly());

        filters.add(mLbl);
        filters.add(monthCombo);
        filters.add(Box.createHorizontalStrut(8));
        filters.add(sLbl);
        filters.add(statusCombo);

        summaryLbl = new JLabel("");
        summaryLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryLbl.setFont(Theme.font(Font.BOLD, 12));
        summaryLbl.setForeground(Theme.textSecondary());
        summaryLbl.setBorder(new EmptyBorder(0, 16, 0, 8));

        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(summaryLbl, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{
            "Bill ID", "Month", "Tenant", "Room", "Rent", "Utilities", "Late Fee", "Total Due", "Paid", "Balance", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UiComponents.createStyledTable(model);
        int[] widths = {70, 74, 130, 56, 78, 78, 72, 86, 78, 82, 118};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        for (int i = 4; i <= 9; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.RIGHT, true));
        }
        table.getColumnModel().getColumn(10).setCellRenderer(new UiComponents.StatusBadgeRenderer());

        card.add(toolbar, BorderLayout.NORTH);
        card.add(UiComponents.wrapTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        String selectedMonth = (String) monthCombo.getSelectedItem();
        monthCombo.removeAllItems();
        for (String m : billingController.getAvailableMonths()) {
            monthCombo.addItem(m);
        }
        if (selectedMonth != null) {
            monthCombo.setSelectedItem(selectedMonth);
        }
        reloadRowsOnly();
    }

    private void reloadRowsOnly() {
        String month = monthCombo.getSelectedItem() == null ? "All" : monthCombo.getSelectedItem().toString();
        String status = statusCombo.getSelectedItem() == null ? "All" : statusCombo.getSelectedItem().toString();
        currentRows = billingController.getBills(month, status);
        model.setRowCount(0);
        double totalCollected = 0;
        double totalBalance = 0;
        for (Bill b : currentRows) {
            Tenant t = tenantController.getTenantById(b.getTenantId());
            Room r = roomController.getRoomById(b.getRoomId());
            double utils = b.getElectricityFee() + b.getWaterFee();
            double late = b.getEffectiveLateFee();
            totalCollected += b.getAmountPaid();
            totalBalance += b.getRemainingBalance();
            model.addRow(new Object[]{
                b.getId(),
                b.getBillingMonth(),
                t == null ? b.getTenantId() : t.getFullName(),
                r == null ? b.getRoomId() : r.getRoomNumber(),
                String.format("%,.0f", b.getBaseRent()),
                String.format("%,.0f", utils),
                b.isLateFeeWaived() ? "Waived" : String.format("%,.0f", late),
                String.format("%,.0f", b.getTotalDue()),
                String.format("%,.0f", b.getAmountPaid()),
                String.format("%,.0f", b.getRemainingBalance()),
                b.getStatus()
            });
        }
        summaryLbl.setText("Collected: " + ReceiptPrinter.money(totalCollected)
            + "   •   Balance: " + ReceiptPrinter.money(totalBalance));
    }

    private Bill selectedBill() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            UiComponents.showError(this, "Please select a bill row first.");
            return null;
        }
        return currentRows.get(row);
    }

    private void previewSelectedReceipt() {
        Bill bill = selectedBill();
        if (bill != null) {
            PaymentReceipt receipt = billingController.buildReceipt(bill);
            new ReceiptDialog(SwingUtilities.getWindowAncestor(this), receipt).setVisible(true);
        }
    }

    private void openGenerateDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        SystemSettings settings = billingController.getSettings();
        JDialog dialog = new JDialog(owner, "Generate Monthly Bills", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        String month = DateUtil.currentMonth();
        JComboBox<String> scopeBox = new JComboBox<>();
        UiComponents.styleCombo(scopeBox);
        scopeBox.addItem("All Active Tenants");
        List<Tenant> activeTenants = tenantController.getActiveTenants();
        for (Tenant t : activeTenants) {
            scopeBox.addItem(t.getId() + " — " + t.getFullName());
        }

        JTextField monthField = UiComponents.createTextField(16);
        monthField.setText(month);
        JTextField dueField = UiComponents.createTextField(16);
        dueField.setText(DateUtil.format(billingController.defaultDueDate(month)));
        JTextField elecField = UiComponents.createTextField(16);
        elecField.setText(String.format("%.2f", settings.getDefaultElectricityFee()));
        JTextField waterField = UiComponents.createTextField(16);
        waterField.setText(String.format("%.2f", settings.getDefaultWaterFee()));

        UiComponents.addFormRow(form, gbc, 0, "Generate For *", scopeBox);
        UiComponents.addFormRow(form, gbc, 1, "Billing Month (YYYY-MM) *", monthField);
        UiComponents.addFormRow(form, gbc, 2, "Due Date (YYYY-MM-DD) *", dueField);
        UiComponents.addFormRow(form, gbc, 3, "Electricity Fee (PHP) *", elecField);
        UiComponents.addFormRow(form, gbc, 4, "Water Fee (PHP) *", waterField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton create = new UiComponents.ActionButton("Generate", UiComponents.ButtonStyle.PRIMARY);
        create.addActionListener(e -> {
            try {
                int idx = scopeBox.getSelectedIndex();
                if (idx == 0) {
                    int count = billingController.generateMonthlyBillsForAllActive(
                        monthField.getText(), dueField.getText(), elecField.getText(), waterField.getText());
                    UiComponents.showInfo(dialog, "Generated " + count + " new bill(s). Existing bills for that month were skipped.");
                } else {
                    Tenant chosen = activeTenants.get(idx - 1);
                    billingController.generateBill(chosen.getId(), monthField.getText(),
                        dueField.getText(), elecField.getText(), waterField.getText());
                    UiComponents.showInfo(dialog, "Bill generated for " + chosen.getFullName() + ".");
                }
                refresh();
                onDataChanged.run();
                dialog.dispose();
            } catch (Exception ex) {
                UiComponents.showError(dialog, ex.getMessage());
            }
        });
        btns.add(cancel);
        btns.add(create);

        root.add(form, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, 340));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void openPaymentDialog() {
        Bill bill = selectedBill();
        if (bill == null) {
            return;
        }
        if (Bill.STATUS_PAID.equals(bill.getStatus())) {
            UiComponents.showInfo(this, "This bill is already paid in full. Use Preview Receipt to print.");
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Record Payment — " + bill.getId(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        long overdue = billingController.getOverdueDays(bill);
        JLabel info = new JLabel(String.format("Remaining: %s  (%d day(s) past due)",
            ReceiptPrinter.money(bill.getRemainingBalance()), overdue));
        info.setFont(Theme.bodyBold());
        info.setForeground(overdue > 0 ? Theme.redFg() : Theme.textPrimary());

        JTextField amountField = UiComponents.createTextField(16);
        amountField.setText(String.format("%.2f", bill.getRemainingBalance()));
        JTextField dateField = UiComponents.createTextField(16);
        dateField.setText(DateUtil.format(LocalDate.now()));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        form.add(info, gbc);
        gbc.gridwidth = 1;
        UiComponents.addFormRow(form, gbc, 1, "Payment Amount (PHP) *", amountField);
        UiComponents.addFormRow(form, gbc, 2, "Payment Date (YYYY-MM-DD) *", dateField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton pay = new UiComponents.ActionButton("Submit & Receipt", UiComponents.ButtonStyle.PRIMARY);
        pay.addActionListener(e -> {
            try {
                PaymentReceipt receipt = billingController.recordPayment(
                    bill.getId(), amountField.getText(), dateField.getText());
                refresh();
                onDataChanged.run();
                dialog.dispose();
                new ReceiptDialog(owner, receipt).setVisible(true);
            } catch (Exception ex) {
                UiComponents.showError(dialog, ex.getMessage());
            }
        });
        btns.add(cancel);
        btns.add(pay);

        root.add(form, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, 240));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void openLateFeeDialog() {
        Bill bill = selectedBill();
        if (bill == null) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Adjust or Waive Late Fee — " + bill.getId(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField feeField = UiComponents.createTextField(16);
        feeField.setText(String.format("%.2f", bill.getLateFee()));
        JCheckBox waiveBox = new JCheckBox("Waive late fee completely", bill.isLateFeeWaived());
        waiveBox.setOpaque(false);
        waiveBox.setFont(Theme.body());
        waiveBox.setForeground(Theme.textPrimary());
        feeField.setEnabled(!waiveBox.isSelected());
        waiveBox.addActionListener(e -> feeField.setEnabled(!waiveBox.isSelected()));

        UiComponents.addFormRow(form, gbc, 0, "Adjusted Late Fee (PHP)", feeField);
        UiComponents.addFormRow(form, gbc, 1, "Waiver", waiveBox);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton save = new UiComponents.ActionButton("Apply", UiComponents.ButtonStyle.PRIMARY);
        save.addActionListener(e -> {
            try {
                billingController.waiveOrAdjustLateFee(bill.getId(), feeField.getText(), waiveBox.isSelected());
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
        dialog.setMinimumSize(new Dimension(420, 220));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
