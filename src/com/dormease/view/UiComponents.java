package com.dormease.view;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.text.JTextComponent;

/**
 * Reusable flat Apple HIG Swing components (rounded cards, flat buttons, status badges, tables).
 */
public final class UiComponents {
    private UiComponents() {}

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fill;
        private Color stroke;

        public RoundedPanel(int radius, Color fill, Color stroke) {
            this.radius = radius;
            this.fill = fill;
            this.stroke = stroke;
            setOpaque(false);
        }

        public void setColors(Color fill, Color stroke) {
            this.fill = fill;
            this.stroke = stroke;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius);
            if (fill != null) {
                g2.setColor(fill);
                g2.fill(shape);
            }
            if (stroke != null) {
                g2.setColor(stroke);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public enum ButtonStyle { PRIMARY, SECONDARY, DANGER }

    public static class ActionButton extends JButton {
        private final ButtonStyle style;
        private final int radius;

        public ActionButton(String text, ButtonStyle style) {
            this(text, style, Theme.RADIUS_CONTROL);
        }

        public ActionButton(String text, ButtonStyle style, int radius) {
            super(text);
            this.style = style;
            this.radius = radius;
            setFont(Theme.bodyBold());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 18, 10, 18));
            setMinimumSize(new Dimension(80, Theme.MIN_TAP_HEIGHT));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 12, Math.max(Theme.MIN_TAP_HEIGHT, d.height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg;
            Color fg;
            Color border = null;
            boolean enabled = isEnabled();
            boolean pressed = getModel().isPressed();
            boolean hover = getModel().isRollover();

            if (!enabled) {
                bg = Theme.grayBg();
                fg = Theme.textTertiary();
            } else if (style == ButtonStyle.PRIMARY) {
                bg = pressed || hover ? Theme.accentHover() : Theme.accent();
                fg = Color.WHITE;
            } else if (style == ButtonStyle.DANGER) {
                bg = pressed || hover ? Theme.dangerHover() : Theme.danger();
                fg = Color.WHITE;
            } else {
                bg = pressed || hover ? Theme.surfaceSubtle() : Theme.card();
                fg = Theme.textPrimary();
                border = Theme.border();
            }

            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius);
            g2.setColor(bg);
            g2.fill(shape);
            if (border != null) {
                g2.setColor(border);
                g2.draw(shape);
            }
            if (hasFocus()) {
                g2.setColor(Theme.accent());
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, getWidth() - 3f, getHeight() - 3f, radius, radius));
            }
            setForeground(fg);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private String badgeText = "";
        private Color badgeBg = Color.LIGHT_GRAY;
        private Color badgeFg = Color.DARK_GRAY;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, false, row, column);
            badgeText = value == null ? "" : value.toString();
            Color[] colors = Theme.badgeColors(badgeText);
            badgeBg = colors[0];
            badgeFg = colors[1];
            setBackground(isSelected ? Theme.tableSelectBg() : (row % 2 == 0 ? Theme.card() : Theme.tableAlt()));
            setOpaque(true);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (badgeText.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font f = Theme.badge();
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();
            int padX = 10;
            int pillH = 24;
            int pillW = Math.min(getWidth() - 12, fm.stringWidth(badgeText) + padX * 2);
            int px = 8;
            int py = (getHeight() - pillH) / 2;
            g2.setColor(badgeBg);
            g2.fill(new RoundRectangle2D.Float(px, py, pillW, pillH, pillH, pillH));
            g2.setColor(badgeFg);
            int tx = px + (pillW - fm.stringWidth(badgeText)) / 2;
            int ty = py + (pillH - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(badgeText, tx, ty);
            g2.dispose();
        }
    }

    public static class BaseCellRenderer extends DefaultTableCellRenderer {
        private final int align;
        private final boolean mono;

        public BaseCellRenderer(int align, boolean mono) {
            this.align = align;
            this.mono = mono;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setHorizontalAlignment(align);
            setFont(mono ? Theme.mono(Font.PLAIN, 12.5f) : Theme.body());
            setForeground(Theme.textPrimary());
            setBackground(isSelected ? Theme.tableSelectBg() : (row % 2 == 0 ? Theme.card() : Theme.tableAlt()));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    public static JTable createStyledTable(TableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.border());
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(Theme.card());
        table.setForeground(Theme.textPrimary());
        table.setSelectionBackground(Theme.tableSelectBg());
        table.setSelectionForeground(Theme.textPrimary());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setDefaultRenderer(Object.class, new BaseCellRenderer(SwingConstants.LEFT, false));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, false, false, row, col);
                setFont(Theme.tableHeader());
                setForeground(Theme.textSecondary());
                setBackground(Theme.surfaceSubtle());
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.border()),
                    new EmptyBorder(0, 12, 0, 12)
                ));
                return this;
            }
        });
        return table;
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.card());
        sp.setBackground(Theme.card());
        return sp;
    }

    public static RoundedPanel kpiCard(String title, String value, String subtitle, UiIcons.Kind iconKind, Color iconTint) {
        RoundedPanel card = new RoundedPanel(Theme.RADIUS_CARD, Theme.card(), Theme.border());
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.caption());
        titleLbl.setForeground(Theme.textSecondary());
        titleLbl.setBorder(new EmptyBorder(0, 0, 0, 8));
        JLabel iconLbl = new JLabel(UiIcons.get(iconKind, 18, iconTint));
        top.add(titleLbl, BorderLayout.CENTER);
        top.add(iconLbl, BorderLayout.EAST);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(Theme.kpiValue());
        valLbl.setForeground(Theme.textPrimary());
        valLbl.setBorder(new EmptyBorder(0, 0, 0, 8));

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(Theme.caption());
        subLbl.setForeground(Theme.textSecondary());
        subLbl.setBorder(new EmptyBorder(0, 0, 0, 8));

        card.add(top, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        styleInput(field);
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleInput(field);
        return field;
    }

    public static void styleInput(JComponent c) {
        c.setFont(Theme.body());
        c.setBackground(Theme.card());
        c.setForeground(Theme.textPrimary());
        if (c instanceof JTextComponent) {
            ((JTextComponent) c).setCaretColor(Theme.textPrimary());
        }
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.border(), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, 40));
    }

    public static void styleCombo(JComboBox<?> box) {
        box.setUI(new FlatComboBoxUI());
        box.setFont(Theme.body());
        box.setBackground(Theme.card());
        box.setForeground(Theme.textPrimary());
        box.setOpaque(true);
        box.setBorder(BorderFactory.createLineBorder(Theme.border(), 1, true));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(Theme.body());
                setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    setBackground(Theme.accentSoft());
                    setForeground(Theme.accent());
                } else {
                    setBackground(Theme.card());
                    setForeground(Theme.textPrimary());
                }
                return this;
            }
        });
        box.setPreferredSize(new Dimension(Math.max(130, box.getPreferredSize().width), 40));
    }

    private static final class FlatComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.card());
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.setColor(Theme.textSecondary());
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            btn.setBorder(BorderFactory.createEmptyBorder());
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Theme.card());
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
                    setBackground(Theme.card());
                }

                @Override
                protected void configureList() {
                    super.configureList();
                    list.setBackground(Theme.card());
                    list.setForeground(Theme.textPrimary());
                    list.setSelectionBackground(Theme.accentSoft());
                    list.setSelectionForeground(Theme.accent());
                }
            };
            return popup;
        }
    }

    public static JPanel pageHeader(String title, String subtitle, JComponent rightActions) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        JPanel left = new JPanel(new BorderLayout(0, 4));
        left.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(Theme.title());
        t.setForeground(Theme.textPrimary());
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.body());
        s.setForeground(Theme.textSecondary());
        left.add(t, BorderLayout.NORTH);
        left.add(s, BorderLayout.CENTER);
        header.add(left, BorderLayout.CENTER);
        if (rightActions != null) {
            header.add(rightActions, BorderLayout.EAST);
        }
        return header;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "DormEase", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "DormEase", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.bodyBold());
        lbl.setForeground(Theme.textPrimary());
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gbc);
    }
}
