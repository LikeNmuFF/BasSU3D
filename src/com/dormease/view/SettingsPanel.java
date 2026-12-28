package com.dormease.view;

import com.dormease.controller.AuthController;
import com.dormease.controller.BillingController;
import com.dormease.model.SystemSettings;
import com.dormease.model.User;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * User & Rate Settings screen (Admin editable; Caretaker read-only with locked notice).
 */
public class SettingsPanel extends JPanel {
    private final AuthController authController;
    private final BillingController billingController;

    private JTextField elecField;
    private JTextField waterField;
    private JTextField graceField;
    private JTextField lateFeeField;
    private DefaultTableModel userModel;
    private JTable userTable;
    private List<User> users;

    public SettingsPanel(AuthController authController, BillingController billingController) {
        this.authController = authController;
        this.billingController = billingController;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.canvas());
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUi();
        refresh();
    }

    private void buildUi() {
        boolean isAdmin = authController.isAdmin();
        JComponent right = null;
        if (!isAdmin) {
            JLabel lock = new JLabel("Read-Only — Admin Access Required",
                UiIcons.get(UiIcons.Kind.LOCK, 14, Theme.amberFg()), SwingConstants.LEFT);
            lock.setFont(Theme.bodyBold());
            lock.setForeground(Theme.amberFg());
            right = lock;
        }
        add(UiComponents.pageHeader(
            "Settings & Access",
            "Default utility charges, late-fee policy, and staff account management.",
            right
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 16));
        body.setOpaque(false);

        // Billing policy card
        UiComponents.RoundedPanel rateCard = new UiComponents.RoundedPanel(
            Theme.RADIUS_CARD, Theme.card(), Theme.border());
        rateCard.setLayout(new BorderLayout(0, 16));
        rateCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel rTitle = new JLabel("Utility & Late-Fee Policy");
        rTitle.setFont(Theme.subheading());
        rTitle.setForeground(Theme.textPrimary());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);

        elecField = UiComponents.createTextField(14);
        waterField = UiComponents.createTextField(14);
        graceField = UiComponents.createTextField(14);
        lateFeeField = UiComponents.createTextField(14);

        elecField.setEnabled(isAdmin);
        waterField.setEnabled(isAdmin);
        graceField.setEnabled(isAdmin);
        lateFeeField.setEnabled(isAdmin);

        UiComponents.addFormRow(form, gbc, 0, "Default Electricity (PHP)", elecField);
        UiComponents.addFormRow(form, gbc, 1, "Default Water (PHP)", waterField);
        UiComponents.addFormRow(form, gbc, 2, "Grace Period (days)", graceField);
        UiComponents.addFormRow(form, gbc, 3, "Daily Late Fee (PHP)", lateFeeField);

        JPanel rateFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rateFooter.setOpaque(false);
        if (isAdmin) {
            UiComponents.ActionButton saveRates = new UiComponents.ActionButton("Save Rates", UiComponents.ButtonStyle.PRIMARY);
            saveRates.addActionListener(e -> saveRates());
            rateFooter.add(saveRates);
        }

        rateCard.add(rTitle, BorderLayout.NORTH);
        rateCard.add(form, BorderLayout.CENTER);
        rateCard.add(rateFooter, BorderLayout.SOUTH);

        // User management card
        UiComponents.RoundedPanel userCard = new UiComponents.RoundedPanel(
            Theme.RADIUS_CARD, Theme.card(), Theme.border());
        userCard.setLayout(new BorderLayout(0, 12));
        userCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel uTitle = new JLabel("Staff Accounts (SHA-256)");
        uTitle.setFont(Theme.subheading());
        uTitle.setForeground(Theme.textPrimary());

        if (isAdmin) {
            userModel = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Role", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            userTable = UiComponents.createStyledTable(userModel);
            userTable.getColumnModel().getColumn(0).setPreferredWidth(58);
            userTable.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
            userTable.getColumnModel().getColumn(4).setCellRenderer(new UiComponents.StatusBadgeRenderer());

            JPanel uBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            uBtns.setOpaque(false);
            UiComponents.ActionButton resetBtn = new UiComponents.ActionButton("Reset Password", UiComponents.ButtonStyle.SECONDARY);
            resetBtn.addActionListener(e -> resetSelectedPassword());
            UiComponents.ActionButton toggleBtn = new UiComponents.ActionButton("Toggle Active", UiComponents.ButtonStyle.SECONDARY);
            toggleBtn.addActionListener(e -> toggleSelectedUser());
            UiComponents.ActionButton addUserBtn = new UiComponents.ActionButton("Add User", UiComponents.ButtonStyle.PRIMARY);
            addUserBtn.setIcon(UiIcons.get(UiIcons.Kind.PLUS, 16, Color.WHITE));
            addUserBtn.addActionListener(e -> openAddUserDialog());
            uBtns.add(resetBtn);
            uBtns.add(toggleBtn);
            uBtns.add(addUserBtn);

            userCard.add(uTitle, BorderLayout.NORTH);
            userCard.add(UiComponents.wrapTable(userTable), BorderLayout.CENTER);
            userCard.add(uBtns, BorderLayout.SOUTH);
        } else {
            JPanel locked = new JPanel();
            locked.setOpaque(false);
            locked.setLayout(new BoxLayout(locked, BoxLayout.Y_AXIS));
            locked.add(Box.createVerticalGlue());
            JLabel ic = new JLabel(UiIcons.get(UiIcons.Kind.LOCK, 32, Theme.textTertiary()));
            ic.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel msg = new JLabel("Account management is restricted to Administrators.");
            msg.setFont(Theme.body());
            msg.setForeground(Theme.textSecondary());
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            locked.add(ic);
            locked.add(Box.createVerticalStrut(12));
            locked.add(msg);
            locked.add(Box.createVerticalGlue());
            userCard.add(uTitle, BorderLayout.NORTH);
            userCard.add(locked, BorderLayout.CENTER);
        }

        body.add(rateCard);
        body.add(userCard);
        add(body, BorderLayout.CENTER);
    }

    public void refresh() {
        SystemSettings s = billingController.getSettings();
        elecField.setText(String.format("%.2f", s.getDefaultElectricityFee()));
        waterField.setText(String.format("%.2f", s.getDefaultWaterFee()));
        graceField.setText(String.valueOf(s.getGracePeriodDays()));
        lateFeeField.setText(String.format("%.2f", s.getDailyLateFee()));

        if (authController.isAdmin() && userModel != null) {
            users = authController.getAllUsers();
            userModel.setRowCount(0);
            for (User u : users) {
                userModel.addRow(new Object[]{
                    u.getId(), u.getUsername(), u.getFullName(), u.getRole(),
                    u.isActive() ? "Active" : "Inactive"
                });
            }
        }
    }

    private void saveRates() {
        try {
            billingController.updateSettings(
                elecField.getText(), waterField.getText(), graceField.getText(), lateFeeField.getText());
            UiComponents.showInfo(this, "Utility and late-fee settings saved.");
        } catch (Exception ex) {
            UiComponents.showError(this, ex.getMessage());
        }
    }

    private User selectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0 || row >= users.size()) {
            UiComponents.showError(this, "Please select a user account first.");
            return null;
        }
        return users.get(row);
    }

    private void resetSelectedPassword() {
        User u = selectedUser();
        if (u == null) {
            return;
        }
        String np = JOptionPane.showInputDialog(this, "Enter new password (min 6 chars) for " + u.getUsername() + ":");
        if (np != null && !np.isEmpty()) {
            try {
                authController.resetPassword(u.getId(), np);
                UiComponents.showInfo(this, "Password updated (salted SHA-256).");
            } catch (Exception ex) {
                UiComponents.showError(this, ex.getMessage());
            }
        }
    }

    private void toggleSelectedUser() {
        User u = selectedUser();
        if (u == null) {
            return;
        }
        try {
            authController.setUserActive(u.getId(), !u.isActive());
            refresh();
        } catch (Exception ex) {
            UiComponents.showError(this, ex.getMessage());
        }
    }

    private void openAddUserDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Add Staff Account", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField userField = UiComponents.createTextField(16);
        JTextField nameField = UiComponents.createTextField(16);
        JPasswordField passField = UiComponents.createPasswordField(16);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{User.ROLE_CARETAKER, User.ROLE_ADMIN});
        UiComponents.styleCombo(roleBox);

        UiComponents.addFormRow(form, gbc, 0, "Username *", userField);
        UiComponents.addFormRow(form, gbc, 1, "Full Name *", nameField);
        UiComponents.addFormRow(form, gbc, 2, "Password (min 6) *", passField);
        UiComponents.addFormRow(form, gbc, 3, "Role *", roleBox);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton create = new UiComponents.ActionButton("Create User", UiComponents.ButtonStyle.PRIMARY);
        create.addActionListener(e -> {
            try {
                authController.createUser(userField.getText(), new String(passField.getPassword()),
                    nameField.getText(), (String) roleBox.getSelectedItem());
                refresh();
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
        dialog.setMinimumSize(new Dimension(420, 290));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
