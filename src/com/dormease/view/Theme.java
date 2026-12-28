package com.dormease.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Apple HIG flat design tokens for Light and Dark mode.
 * No gradients, glows, neon, or decorative glassmorphism.
 */
public final class Theme {
    private static boolean dark = false;
    private static final String SANS_FAMILY = pickFont("SF Pro Text", "Inter", "Segoe UI", Font.SANS_SERIF);
    private static final String MONO_FAMILY = pickFont("SF Mono", "JetBrains Mono", "Consolas", Font.MONOSPACED);

    public static final int RADIUS_CARD = 12;
    public static final int RADIUS_CONTROL = 10;
    public static final int MIN_TAP_HEIGHT = 44;

    private Theme() {}

    public static boolean isDark() {
        return dark;
    }

    public static void setDark(boolean darkMode) {
        dark = darkMode;
    }

    public static void toggleDark() {
        dark = !dark;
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

    // Typography
    public static Font font(int style, float size) {
        return new Font(SANS_FAMILY, style, Math.round(size));
    }

    public static Font mono(int style, float size) {
        return new Font(MONO_FAMILY, style, Math.round(size));
    }

    public static Font title()      { return font(Font.BOLD, 24); }
    public static Font heading()    { return font(Font.BOLD, 17); }
    public static Font subheading() { return font(Font.BOLD, 14); }
    public static Font body()       { return font(Font.PLAIN, 13); }
    public static Font bodyBold()   { return font(Font.BOLD, 13); }
    public static Font caption()    { return font(Font.PLAIN, 12); }
    public static Font badge()      { return font(Font.BOLD, 11); }
    public static Font kpiValue()   { return font(Font.BOLD, 26); }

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
