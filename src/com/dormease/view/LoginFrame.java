package com.dormease.view;

import com.dormease.controller.*;
import com.dormease.model.User;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Role-based login window with SHA-256 verification and password visibility toggle.
 */
public class LoginFrame extends JFrame {
    private final AuthController authController;
    private final RoomController roomController;
    private final TenantController tenantController;
    private final BillingController billingController;
    private final MaintenanceController maintenanceController;
    private final DashboardController dashboardController;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginFrame(AuthController authController, RoomController roomController,
                      TenantController tenantController, BillingController billingController,
                      MaintenanceController maintenanceController, DashboardController dashboardController) {
        super("DormEase — Sign In");
        this.authController = authController;
        this.roomController = roomController;
        this.tenantController = tenantController;
        this.billingController = billingController;
        this.maintenanceController = maintenanceController;
        this.dashboardController = dashboardController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 610);
        setMinimumSize(new Dimension(460, 560));
        setLocationRelativeTo(null);
        setContentPane(buildContent());
    }

    private JPanel buildContent() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(Theme.canvas());
        bg.setBorder(new EmptyBorder(32, 32, 32, 32));

        UiComponents.RoundedPanel card = new UiComponents.RoundedPanel(16, Theme.card(), Theme.border());
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 32, 28, 32));
        card.setPreferredSize(new Dimension(412, 500));

        // Brand icon badge
        UiComponents.RoundedPanel iconWrap = new UiComponents.RoundedPanel(12, Theme.accentSoft(), null);
        iconWrap.setLayout(new GridBagLayout());
        iconWrap.setPreferredSize(new Dimension(52, 52));
        iconWrap.setMaximumSize(new Dimension(52, 52));
        iconWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconWrap.add(new JLabel(UiIcons.get(UiIcons.Kind.HOME, 26, Theme.accent())));

        JLabel title = new JLabel("DormEase");
        title.setFont(Theme.display(26f, -0.025f));
        title.setForeground(Theme.textPrimary());
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Boarding House & Dormitory Management");
        subtitle.setFont(Theme.caption());
        subtitle.setForeground(Theme.textSecondary());
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(Theme.bodyBold());
        userLbl.setForeground(Theme.textPrimary());
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        usernameField = UiComponents.createTextField(20);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        usernameField.setPreferredSize(new Dimension(316, 44));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(Theme.bodyBold());
        passLbl.setForeground(Theme.textPrimary());
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        passLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        passwordField = UiComponents.createPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passwordField.setPreferredSize(new Dimension(316, 44));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        char defaultEcho = passwordField.getEchoChar();

        JCheckBox showPass = new JCheckBox("Show password");
        showPass.setOpaque(false);
        showPass.setFont(Theme.caption());
        showPass.setForeground(Theme.textSecondary());
        showPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPass.addActionListener(e -> passwordField.setEchoChar(showPass.isSelected() ? (char) 0 : defaultEcho));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.caption());
        errorLabel.setForeground(Theme.redFg());
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        UiComponents.ActionButton loginBtn = new UiComponents.ActionButton("Sign In", UiComponents.ButtonStyle.PRIMARY);
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);

        UiComponents.RoundedPanel hint = new UiComponents.RoundedPanel(10, Theme.surfaceSubtle(), Theme.border());
        hint.setLayout(new BoxLayout(hint, BoxLayout.Y_AXIS));
        hint.setBorder(new EmptyBorder(10, 14, 10, 14));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JLabel hintTitle = new JLabel("Demo Accounts (SHA-256 Verified)");
        hintTitle.setFont(Theme.semibold(11.5f));
        hintTitle.setForeground(Theme.textSecondary());
        JLabel hintAdmin = new JLabel("Admin:     admin / admin123");
        hintAdmin.setFont(Theme.mono(Font.PLAIN, 11f));
        hintAdmin.setForeground(Theme.textSecondary());
        JLabel hintCare = new JLabel("Caretaker: caretaker / care123");
        hintCare.setFont(Theme.mono(Font.PLAIN, 11f));
        hintCare.setForeground(Theme.textSecondary());
        hint.add(hintTitle);
        hint.add(Box.createVerticalStrut(4));
        hint.add(hintAdmin);
        hint.add(Box.createVerticalStrut(2));
        hint.add(hintCare);

        // Form wrapper to keep left alignment under centered brand header
        JPanel formWrap = new JPanel();
        formWrap.setOpaque(false);
        formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
        formWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        formWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 345));
        formWrap.add(userLbl);
        formWrap.add(Box.createVerticalStrut(6));
        formWrap.add(usernameField);
        formWrap.add(Box.createVerticalStrut(14));
        formWrap.add(passLbl);
        formWrap.add(Box.createVerticalStrut(6));
        formWrap.add(passwordField);
        formWrap.add(Box.createVerticalStrut(6));
        formWrap.add(showPass);
        formWrap.add(Box.createVerticalStrut(6));
        formWrap.add(errorLabel);
        formWrap.add(Box.createVerticalStrut(8));
        formWrap.add(loginBtn);
        formWrap.add(Box.createVerticalStrut(16));
        formWrap.add(hint);

        card.add(iconWrap);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(formWrap);

        bg.add(card);
        return bg;
    }

    public void showValidationError(String message) {
        errorLabel.setText(message);
    }

    private void attemptLogin() {
        errorLabel.setText(" ");
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            User user = authController.login(username, password);
            MainFrame mainFrame = new MainFrame(
                user, authController, roomController, tenantController,
                billingController, maintenanceController, dashboardController
            );
            mainFrame.setVisible(true);
            dispose();
        } catch (IllegalArgumentException | SecurityException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }
}
