package com.dormease.view;

import com.dormease.model.PaymentReceipt;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Modal preview dialog for formatted payment receipts with Print and Save TXT actions.
 */
public class ReceiptDialog extends JDialog {
    private final PaymentReceipt receipt;

    public ReceiptDialog(Window owner, PaymentReceipt receipt) {
        super(owner, "Payment Receipt — " + receipt.getReceiptNumber(), ModalityType.APPLICATION_MODAL);
        this.receipt = receipt;
        setSize(520, 620);
        setLocationRelativeTo(owner);
        setContentPane(buildContent());
    }

    public JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Official Payment Receipt");
        title.setFont(Theme.heading());
        title.setForeground(Theme.textPrimary());
        JLabel sub = new JLabel("Preview, print via system printer, or save as plain text.");
        sub.setFont(Theme.caption());
        sub.setForeground(Theme.textSecondary());
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);

        UiComponents.RoundedPanel paper = new UiComponents.RoundedPanel(
            Theme.RADIUS_CARD, Theme.card(), Theme.border());
        paper.setLayout(new BorderLayout());
        paper.setBorder(new EmptyBorder(16, 16, 16, 16));

        JTextArea area = new JTextArea(ReceiptPrinter.formatReceipt(receipt));
        area.setEditable(false);
        area.setFont(Theme.mono(Font.PLAIN, 12));
        area.setBackground(Theme.card());
        area.setForeground(Theme.textPrimary());
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setCaretPosition(0);

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.card());
        paper.add(sp, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        UiComponents.ActionButton saveBtn = new UiComponents.ActionButton("Save TXT", UiComponents.ButtonStyle.SECONDARY);
        saveBtn.setIcon(UiIcons.get(UiIcons.Kind.EXPORT, 16, Theme.textPrimary()));
        saveBtn.addActionListener(e -> saveReceipt());

        UiComponents.ActionButton printBtn = new UiComponents.ActionButton("Print Receipt", UiComponents.ButtonStyle.PRIMARY);
        printBtn.setIcon(UiIcons.get(UiIcons.Kind.PRINT, 16, Color.WHITE));
        printBtn.addActionListener(e -> printReceipt());

        UiComponents.ActionButton closeBtn = new UiComponents.ActionButton("Close", UiComponents.ButtonStyle.SECONDARY);
        closeBtn.addActionListener(e -> dispose());

        actions.add(closeBtn);
        actions.add(saveBtn);
        actions.add(printBtn);

        root.add(head, BorderLayout.NORTH);
        root.add(paper, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void printReceipt() {
        try {
            if (ReceiptPrinter.printReceipt(receipt)) {
                UiComponents.showInfo(this, "Receipt sent to printer.");
            }
        } catch (Exception ex) {
            UiComponents.showError(this, "Printing failed: " + ex.getMessage());
        }
    }

    private void saveReceipt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(receipt.getReceiptNumber() + ".txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path target = chooser.getSelectedFile().toPath();
                ReceiptPrinter.saveToFile(receipt, target);
                UiComponents.showInfo(this, "Receipt saved to:\n" + target);
            } catch (Exception ex) {
                UiComponents.showError(this, "Could not save receipt: " + ex.getMessage());
            }
        }
    }
}
