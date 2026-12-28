package com.dormease.view;

import com.dormease.controller.AuthController;
import com.dormease.controller.RoomController;
import com.dormease.model.Room;
import com.dormease.util.ReceiptPrinter;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Room & Bed Allocation screen with capacity tracking, filtering, and Admin CRUD dialogs.
 */
public class RoomPanel extends JPanel {
    private final AuthController authController;
    private final RoomController roomController;
    private final Runnable onDataChanged;

    private JTextField searchField;
    private JComboBox<String> statusCombo;
    private DefaultTableModel model;
    private JTable table;
    private List<Room> currentRows;

    public RoomPanel(AuthController authController, RoomController roomController, Runnable onDataChanged) {
        this.authController = authController;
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
        if (authController.isAdmin()) {
            UiComponents.ActionButton addBtn = new UiComponents.ActionButton("Add Room", UiComponents.ButtonStyle.PRIMARY);
            addBtn.setIcon(UiIcons.get(UiIcons.Kind.PLUS, 16, Color.WHITE));
            addBtn.addActionListener(e -> openRoomDialog(null));

            UiComponents.ActionButton editBtn = new UiComponents.ActionButton("Edit", UiComponents.ButtonStyle.SECONDARY);
            editBtn.addActionListener(e -> editSelected());

            UiComponents.ActionButton delBtn = new UiComponents.ActionButton("Deactivate", UiComponents.ButtonStyle.DANGER);
            delBtn.addActionListener(e -> deactivateSelected());

            actions.add(editBtn);
            actions.add(delBtn);
            actions.add(addBtn);
        } else {
            JLabel lock = new JLabel("View Only — Room edits require Admin", UiIcons.get(UiIcons.Kind.LOCK, 14, Theme.textSecondary()), SwingConstants.LEFT);
            lock.setFont(Theme.caption());
            lock.setForeground(Theme.textSecondary());
            actions.add(lock);
        }
        add(UiComponents.pageHeader("Rooms & Beds", "Monitor capacities, monthly rates, and automatic occupancy status.", actions), BorderLayout.NORTH);

        UiComponents.RoundedPanel card = new UiComponents.RoundedPanel(Theme.RADIUS_CARD, Theme.card(), Theme.border());
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        searchField = UiComponents.createTextField(24);
        searchField.putClientProperty("JTextField.placeholderText", "Search room number, floor, or type...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterRight.setOpaque(false);
        JLabel fLbl = new JLabel("Status:");
        fLbl.setFont(Theme.caption());
        fLbl.setForeground(Theme.textSecondary());
        statusCombo = new JComboBox<>(new String[]{
            "All", Room.STATUS_AVAILABLE, Room.STATUS_PARTIAL, Room.STATUS_FULL, Room.STATUS_MAINTENANCE
        });
        UiComponents.styleCombo(statusCombo);
        statusCombo.addActionListener(e -> refresh());
        filterRight.add(fLbl);
        filterRight.add(statusCombo);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(filterRight, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{
            "Room No.", "Floor", "Type", "Occupancy", "Open Beds", "Monthly Rate", "Status"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = UiComponents.createStyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(0).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.LEFT, true));
        table.getColumnModel().getColumn(1).setPreferredWidth(65);
        table.getColumnModel().getColumn(2).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.CENTER, true));
        table.getColumnModel().getColumn(4).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.CENTER, true));
        table.getColumnModel().getColumn(5).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setCellRenderer(new UiComponents.BaseCellRenderer(SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(6).setPreferredWidth(155);
        table.getColumnModel().getColumn(6).setCellRenderer(new UiComponents.StatusBadgeRenderer());

        card.add(toolbar, BorderLayout.NORTH);
        card.add(UiComponents.wrapTable(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    public void refresh() {
        currentRows = roomController.getRooms(searchField.getText(), (String) statusCombo.getSelectedItem());
        model.setRowCount(0);
        for (Room r : currentRows) {
            int occupied = roomController.getOccupiedCount(r.getId());
            int open = roomController.getAvailableSlots(r);
            model.addRow(new Object[]{
                "Room " + r.getRoomNumber(),
                "Floor " + r.getFloor(),
                r.getType(),
                occupied + " / " + r.getCapacity(),
                open,
                ReceiptPrinter.money(r.getMonthlyRate()),
                r.getStatus()
            });
        }
    }

    private Room selectedRoom() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            UiComponents.showError(this, "Please select a room row first.");
            return null;
        }
        return currentRows.get(row);
    }

    private void editSelected() {
        Room room = selectedRoom();
        if (room != null) {
            openRoomDialog(room);
        }
    }

    private void deactivateSelected() {
        Room room = selectedRoom();
        if (room == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Deactivate Room " + room.getRoomNumber() + "? It must have zero active tenants.",
            "Confirm Deactivate", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                roomController.deactivateRoom(room.getId());
                refresh();
                onDataChanged.run();
            } catch (Exception ex) {
                UiComponents.showError(this, ex.getMessage());
            }
        }
    }

    private void openRoomDialog(Room existing) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, existing == null ? "Add Room" : "Edit Room " + existing.getRoomNumber(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.canvas());
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField numField = UiComponents.createTextField(16);
        JTextField floorField = UiComponents.createTextField(16);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{Room.TYPE_SINGLE, Room.TYPE_DOUBLE, Room.TYPE_BED_SPACER});
        UiComponents.styleCombo(typeBox);
        JTextField capField = UiComponents.createTextField(16);
        JTextField rateField = UiComponents.createTextField(16);
        JCheckBox maintBox = new JCheckBox("Mark as Under Maintenance");
        maintBox.setOpaque(false);
        maintBox.setFont(Theme.body());
        maintBox.setForeground(Theme.textPrimary());

        if (existing != null) {
            numField.setText(existing.getRoomNumber());
            floorField.setText(String.valueOf(existing.getFloor()));
            typeBox.setSelectedItem(existing.getType());
            capField.setText(String.valueOf(existing.getCapacity()));
            rateField.setText(String.format("%.2f", existing.getMonthlyRate()));
            maintBox.setSelected(Room.STATUS_MAINTENANCE.equals(existing.getStatus()));
        }

        UiComponents.addFormRow(form, gbc, 0, "Room Number *", numField);
        UiComponents.addFormRow(form, gbc, 1, "Floor *", floorField);
        UiComponents.addFormRow(form, gbc, 2, "Room Type *", typeBox);
        UiComponents.addFormRow(form, gbc, 3, "Bed Capacity *", capField);
        UiComponents.addFormRow(form, gbc, 4, "Monthly Rate (PHP) *", rateField);
        if (existing != null) {
            UiComponents.addFormRow(form, gbc, 5, "Maintenance", maintBox);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        UiComponents.ActionButton cancel = new UiComponents.ActionButton("Cancel", UiComponents.ButtonStyle.SECONDARY);
        cancel.addActionListener(e -> dialog.dispose());
        UiComponents.ActionButton save = new UiComponents.ActionButton("Save Room", UiComponents.ButtonStyle.PRIMARY);
        save.addActionListener(e -> {
            try {
                if (existing == null) {
                    roomController.addRoom(numField.getText(), floorField.getText(),
                        (String) typeBox.getSelectedItem(), capField.getText(), rateField.getText());
                } else {
                    roomController.updateRoom(existing.getId(), numField.getText(), floorField.getText(),
                        (String) typeBox.getSelectedItem(), capField.getText(), rateField.getText(), maintBox.isSelected());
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
        dialog.setMinimumSize(new Dimension(420, 340));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
