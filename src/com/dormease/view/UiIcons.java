package com.dormease.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Consistent 1.75px rounded line icons drawn with Graphics2D (no emojis).
 */
public final class UiIcons {
    public enum Kind {
        HOME, DASHBOARD, ROOMS, TENANTS, BILLING, MAINTENANCE, SETTINGS,
        SEARCH, PLUS, PRINT, EXPORT, SUN, MOON, LOCK, USER, LOGOUT, CHECK, ALERT
    }

    private UiIcons() {}

    public static Icon get(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color);
            float stroke = Math.max(1.4f, size / 11.5f);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float s = size;

            switch (kind) {
                case HOME: {
                    Path2D roof = new Path2D.Float();
                    roof.moveTo(s * 0.14f, s * 0.50f);
                    roof.lineTo(s * 0.50f, s * 0.16f);
                    roof.lineTo(s * 0.86f, s * 0.50f);
                    g2.draw(roof);
                    Path2D body = new Path2D.Float();
                    body.moveTo(s * 0.24f, s * 0.44f);
                    body.lineTo(s * 0.24f, s * 0.84f);
                    body.lineTo(s * 0.76f, s * 0.84f);
                    body.lineTo(s * 0.76f, s * 0.44f);
                    g2.draw(body);
                    g2.draw(new RoundRectangle2D.Float(s * 0.42f, s * 0.58f, s * 0.16f, s * 0.26f, 2, 2));
                    break;
                }
                case DASHBOARD: {
                    float gap = s * 0.10f;
                    float cell = s * 0.31f;
                    g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.14f, cell, cell, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(s * 0.14f + cell + gap, s * 0.14f, cell, cell, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.14f + cell + gap, cell, cell, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(s * 0.14f + cell + gap, s * 0.14f + cell + gap, cell, cell, 3, 3));
                    break;
                }
                case ROOMS: {
                    g2.draw(new Line2D.Float(s * 0.14f, s * 0.26f, s * 0.14f, s * 0.80f));
                    g2.draw(new Line2D.Float(s * 0.14f, s * 0.62f, s * 0.86f, s * 0.62f));
                    g2.draw(new Line2D.Float(s * 0.86f, s * 0.48f, s * 0.86f, s * 0.80f));
                    g2.draw(new RoundRectangle2D.Float(s * 0.26f, s * 0.40f, s * 0.22f, s * 0.14f, 3, 3));
                    g2.draw(new Line2D.Float(s * 0.54f, s * 0.46f, s * 0.80f, s * 0.46f));
                    break;
                }
                case TENANTS: {
                    g2.draw(new Ellipse2D.Float(s * 0.32f, s * 0.18f, s * 0.36f, s * 0.36f));
                    g2.draw(new Arc2D.Float(s * 0.16f, s * 0.58f, s * 0.68f, s * 0.48f, 0, 180, Arc2D.OPEN));
                    break;
                }
                case BILLING: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.18f, s * 0.14f, s * 0.64f, s * 0.72f, 4, 4));
                    g2.draw(new Line2D.Float(s * 0.33f, s * 0.36f, s * 0.67f, s * 0.36f));
                    g2.draw(new Line2D.Float(s * 0.33f, s * 0.52f, s * 0.67f, s * 0.52f));
                    g2.draw(new Line2D.Float(s * 0.33f, s * 0.68f, s * 0.54f, s * 0.68f));
                    break;
                }
                case MAINTENANCE: {
                    Path2D wrench = new Path2D.Float();
                    wrench.moveTo(s * 0.22f, s * 0.78f);
                    wrench.lineTo(s * 0.56f, s * 0.44f);
                    g2.draw(wrench);
                    g2.draw(new Arc2D.Float(s * 0.48f, s * 0.14f, s * 0.36f, s * 0.36f, 110, 260, Arc2D.OPEN));
                    g2.draw(new Line2D.Float(s * 0.22f, s * 0.78f, s * 0.18f, s * 0.74f));
                    break;
                }
                case SETTINGS: {
                    g2.draw(new Ellipse2D.Float(s * 0.34f, s * 0.34f, s * 0.32f, s * 0.32f));
                    g2.draw(new Ellipse2D.Float(s * 0.18f, s * 0.18f, s * 0.64f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.08f, s * 0.50f, s * 0.18f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.82f, s * 0.50f, s * 0.92f));
                    g2.draw(new Line2D.Float(s * 0.08f, s * 0.50f, s * 0.18f, s * 0.50f));
                    g2.draw(new Line2D.Float(s * 0.82f, s * 0.50f, s * 0.92f, s * 0.50f));
                    break;
                }
                case SEARCH: {
                    g2.draw(new Ellipse2D.Float(s * 0.16f, s * 0.16f, s * 0.52f, s * 0.52f));
                    g2.draw(new Line2D.Float(s * 0.62f, s * 0.62f, s * 0.84f, s * 0.84f));
                    break;
                }
                case PLUS: {
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.20f, s * 0.50f, s * 0.80f));
                    g2.draw(new Line2D.Float(s * 0.20f, s * 0.50f, s * 0.80f, s * 0.50f));
                    break;
                }
                case PRINT: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.36f, s * 0.72f, s * 0.34f, 4, 4));
                    g2.draw(new RoundRectangle2D.Float(s * 0.28f, s * 0.16f, s * 0.44f, s * 0.20f, 2, 2));
                    g2.draw(new RoundRectangle2D.Float(s * 0.28f, s * 0.58f, s * 0.44f, s * 0.28f, 2, 2));
                    break;
                }
                case EXPORT: {
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.16f, s * 0.50f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.32f, s * 0.46f, s * 0.50f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.68f, s * 0.46f, s * 0.50f, s * 0.64f));
                    g2.draw(new Line2D.Float(s * 0.18f, s * 0.80f, s * 0.82f, s * 0.80f));
                    break;
                }
                case SUN: {
                    g2.draw(new Ellipse2D.Float(s * 0.31f, s * 0.31f, s * 0.38f, s * 0.38f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.10f, s * 0.50f, s * 0.20f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.80f, s * 0.50f, s * 0.90f));
                    g2.draw(new Line2D.Float(s * 0.10f, s * 0.50f, s * 0.20f, s * 0.50f));
                    g2.draw(new Line2D.Float(s * 0.80f, s * 0.50f, s * 0.90f, s * 0.50f));
                    break;
                }
                case MOON: {
                    g2.draw(new Arc2D.Float(s * 0.18f, s * 0.18f, s * 0.64f, s * 0.64f, 45, 250, Arc2D.OPEN));
                    g2.draw(new Arc2D.Float(s * 0.36f, s * 0.14f, s * 0.48f, s * 0.48f, 190, 140, Arc2D.OPEN));
                    break;
                }
                case LOCK: {
                    g2.draw(new RoundRectangle2D.Float(s * 0.20f, s * 0.46f, s * 0.60f, s * 0.38f, 4, 4));
                    g2.draw(new Arc2D.Float(s * 0.30f, s * 0.18f, s * 0.40f, s * 0.46f, 0, 180, Arc2D.OPEN));
                    break;
                }
                case USER: {
                    g2.draw(new Ellipse2D.Float(s * 0.32f, s * 0.18f, s * 0.36f, s * 0.36f));
                    g2.draw(new Arc2D.Float(s * 0.18f, s * 0.58f, s * 0.64f, s * 0.44f, 0, 180, Arc2D.OPEN));
                    break;
                }
                case LOGOUT: {
                    Path2D door = new Path2D.Float();
                    door.moveTo(s * 0.44f, s * 0.18f);
                    door.lineTo(s * 0.18f, s * 0.18f);
                    door.lineTo(s * 0.18f, s * 0.82f);
                    door.lineTo(s * 0.44f, s * 0.82f);
                    g2.draw(door);
                    g2.draw(new Line2D.Float(s * 0.38f, s * 0.50f, s * 0.84f, s * 0.50f));
                    g2.draw(new Line2D.Float(s * 0.66f, s * 0.32f, s * 0.84f, s * 0.50f));
                    g2.draw(new Line2D.Float(s * 0.66f, s * 0.68f, s * 0.84f, s * 0.50f));
                    break;
                }
                case CHECK: {
                    Path2D check = new Path2D.Float();
                    check.moveTo(s * 0.20f, s * 0.54f);
                    check.lineTo(s * 0.42f, s * 0.74f);
                    check.lineTo(s * 0.82f, s * 0.28f);
                    g2.draw(check);
                    break;
                }
                case ALERT: {
                    Path2D tri = new Path2D.Float();
                    tri.moveTo(s * 0.50f, s * 0.14f);
                    tri.lineTo(s * 0.86f, s * 0.82f);
                    tri.lineTo(s * 0.14f, s * 0.82f);
                    tri.closePath();
                    g2.draw(tri);
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.40f, s * 0.50f, s * 0.60f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.70f, s * 0.50f, s * 0.72f));
                    break;
                }
            }
            g2.dispose();
        }
    }
}
