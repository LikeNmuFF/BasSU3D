package com.dormease.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.UIManager;

/**
 * Apple HIG flat design tokens for Light and Dark mode.
 * No gradients, glows, neon, or decorative glassmorphism.
 */
public final class Theme {
    private static boolean dark = false;
    private static final String DISPLAY_FAMILY  = pickFont("SF Pro Display", "Inter", "Segoe UI Variable", "Segoe UI", Font.SANS_SERIF);
    private static final String SEMIBOLD_FAMILY = pickFont("SF Pro Text", "Inter", "Segoe UI Semibold", "Segoe UI", Font.SANS_SERIF);
    private static final String BODY_FAMILY     = pickFont("SF Pro Text", "Inter", "Segoe UI Variable", "Segoe UI", Font.SANS_SERIF);
    private static final String MONO_FAMILY     = pickFont("SF Mono", "Cascadia Mono", "JetBrains Mono", "Consolas", Font.MONOSPACED);
    // "Segoe UI Semibold" is already 600 weight; applying Font.BOLD would double-bold it
    private static final int SEMIBOLD_STYLE     = SEMIBOLD_FAMILY.equals("Segoe UI Semibold") ? Font.PLAIN : Font.BOLD;

    public static final int RADIUS_CARD = 12;
    public static final int RADIUS_CONTROL = 10;
    public static final int MIN_TAP_HEIGHT = 44;

    private Theme() {}

    public static boolean isDark() {
        return dark;
    }

    public static void setDark(boolean darkMode) {
        dark = darkMode;
        applyUiDefaults();
    }

    public static void toggleDark() {
        dark = !dark;
        applyUiDefaults();
    }

    public static void applyUiDefaults() {
        UIManager.put("ComboBox.background", card());
        UIManager.put("ComboBox.foreground", textPrimary());
        UIManager.put("ComboBox.selectionBackground", accentSoft());
        UIManager.put("ComboBox.selectionForeground", accent());
        UIManager.put("List.background", card());
        UIManager.put("List.foreground", textPrimary());
        UIManager.put("List.selectionBackground", accentSoft());
        UIManager.put("List.selectionForeground", accent());
        UIManager.put("OptionPane.background", canvas());
        UIManager.put("OptionPane.messageForeground", textPrimary());
        UIManager.put("Panel.background", canvas());
    }

    // Core surface and text tokens
    public static Color canvas()        { return dark ? new Color(0x1C1C1E) : new Color(0xF2F2F7); }
    public static Color card()          { return dark ? new Color(0x2C2C2E) : new Color(0xFFFFFF); }
    public static Color sidebar()       { return dark ? new Color(0x242426) : new Color(0xFFFFFF); }
    public static Color surfaceSubtle() { return dark ? new Color(0x3A3A3C) : new Color(0xF7F7FA); }
    public static Color border()        { return dark ? new Color(0x38383A) : new Color(0xE5E5EA); }
    public static Color textPrimary()   { return dark ? new Color(0xF2F2F7) : new Color(0x1C1C1E); }
    public static Color textSecondary() { return dark ? new Color(0xAEAEB2) : new Color(0x6E6E73); }
    public static Color textTertiary()  { return dark ? new Color(0x8E8E93) : new Color(0x8E8E93); }
    public static Color accent()        { return dark ? new Color(0x0A84FF) : new Color(0x007AFF); }
    public static Color accentHover()   { return dark ? new Color(0x3395FF) : new Color(0x0066D6); }
    public static Color accentSoft()    { return dark ? new Color(0x1A3452) : new Color(0xE8F2FF); }

    // Semantic status colors (background tint + readable foreground >= 4.5:1)
    public static Color greenBg()  { return dark ? new Color(0x183924) : new Color(0xE6F6EC); }
    public static Color greenFg()  { return dark ? new Color(0x52D681) : new Color(0x146C34); }
    public static Color amberBg()  { return dark ? new Color(0x3D2E12) : new Color(0xFFF3D6); }
    public static Color amberFg()  { return dark ? new Color(0xFFB340) : new Color(0x8A5200); }
    public static Color redBg()    { return dark ? new Color(0x421E1E) : new Color(0xFDEAEA); }
    public static Color redFg()    { return dark ? new Color(0xFF6961) : new Color(0xA61D1D); }
    public static Color grayBg()   { return dark ? new Color(0x3A3A3C) : new Color(0xECECEF); }
    public static Color grayFg()   { return dark ? new Color(0xC7C7CC) : new Color(0x48484A); }
    public static Color danger()   { return dark ? new Color(0xFF453A) : new Color(0xD70015); }
    public static Color dangerHover() { return dark ? new Color(0xFF6259) : new Color(0xB30012); }

    public static Color tableAlt() { return dark ? new Color(0x262628) : new Color(0xFAFAFC); }
    public static Color tableSelectBg() { return dark ? new Color(0x1E3A5F) : new Color(0xEBF4FF); }

    // Typography (optical display / semibold UI / body / tabular mono pairing)
    public static Font font(int style, float size) {
        return new Font(BODY_FAMILY, style, Math.round(size));
    }

    public static Font display(float size, float tracking) {
        return tracked(new Font(DISPLAY_FAMILY, Font.BOLD, Math.round(size)), tracking);
    }

    public static Font semibold(float size) {
        return new Font(SEMIBOLD_FAMILY, SEMIBOLD_STYLE, Math.round(size));
    }

    public static Font mono(int style, float size) {
        return new Font(MONO_FAMILY, style, Math.round(size));
    }

    public static Font title()       { return display(24f, -0.02f); }
    public static Font heading()     { return display(17f, -0.015f); }
    public static Font kpiValue()    { return display(26f, -0.025f); }
    public static Font subheading()  { return semibold(14.5f); }
    public static Font body()        { return font(Font.PLAIN, 13f); }
    public static Font bodyBold()    { return semibold(13f); }
    public static Font tableHeader() { return semibold(12f); }
    public static Font caption()     { return font(Font.PLAIN, 12f); }
    public static Font badge()       { return tracked(semibold(11.5f), 0.01f); }

    private static Font tracked(Font base, float tracking) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.TRACKING, tracking);
        return base.deriveFont(attrs);
    }

    public static Color[] badgeColors(String status) {
        if (status == null) {
            return new Color[]{grayBg(), grayFg()};
        }
        String s = status.trim().toLowerCase();
        if (s.equals("available") || s.equals("paid") || s.equals("resolved") || s.equals("active")) {
            return new Color[]{greenBg(), greenFg()};
        }
        if (s.equals("partially occupied") || s.equals("partially paid") || s.equals("in progress")
                || s.equals("medium") || s.contains("expiring")) {
            return new Color[]{amberBg(), amberFg()};
        }
        if (s.equals("full") || s.equals("unpaid") || s.equals("overdue")
                || s.equals("high") || s.equals("open") || s.equals("expired")) {
            return new Color[]{redBg(), redFg()};
        }
        return new Color[]{grayBg(), grayFg()};
    }

    private static String pickFont(String... candidates) {
        try {
            String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            Set<String> set = new HashSet<>(Arrays.asList(available));
            for (String c : candidates) {
                if (set.contains(c)) {
                    return c;
                }
            }
        } catch (Throwable ignored) {}
        return candidates[candidates.length - 1];
    }
}
